/**
 * @author Nekicj - 27674 Always Kiroshi
 *
 * AsmitSuri v2 — Turret controller with:
 *   • EMA-smoothed velocities (убирает шум одометрии)
 *   • Acceleration estimation (учитывает инерцию при торможении/разгоне)
 *   • Iterative flight-time solver (3 итерации = точная компенсация движения)
 *   • Deceleration detection (демпфирует lead при резкой остановке)
 *   • EMA-smoothed output angle (убирает дрожание сервы)
 */

package org.firstinspires.ftc.teamcode.Controllers.TurretControllers;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Components.asmServoEx;

@Config
public class AsmitSuriPisya {

    private asmServoEx turretServoLeft;
    private asmServoEx turretServoRight;

    // ==================== ROBOT STATE ====================

    private Pose robotPose = new Pose(0, 0, 0);

    private double rawVelX = 0, rawVelY = 0, rawAngVel = 0;

    private double smoothVelX = 0, smoothVelY = 0, smoothAngVel = 0;

    private double smoothAccelX = 0, smoothAccelY = 0;

    private final ElapsedTime globalTimer = new ElapsedTime();
    private double lastLoopTime  = 0;
    private double lastVelTime   = 0;

    // ==================== TUNABLE PARAMS (FTC Dashboard) ====================

    /** Сглаживание входных скоростей. 1.0 = без фильтра, 0.1 = сильный фильтр */
    public static double VEL_ALPHA   = 0.30;

    /** Сглаживание ускорения. Меньше = медленнее реагирует, меньше шума */
    public static double ACCEL_ALPHA = 0.12;

    /**
     * Сглаживание выходного угла. 1.0 = без сглаживания (быстро, но дрожит),
     * 0.3 = плавно (небольшая задержка, зато стабильно)
     */
    public static double ANGLE_ALPHA = 0.45;

    /** Сколько итераций делает решатель времени полёта (3 — достаточно) */
    public static int ITERATION_COUNT = 3;

    /** Скорость снаряда в дюймах/сек */
    public static double BALL_SPEED = 4.0;

    /** Ограничения времени полёта */
    public static double MIN_FLIGHT_TIME = 0.08;
    public static double MAX_FLIGHT_TIME = 0.35;

    /**
     * Насколько ускорение влияет на предсказание.
     * 0 = игнорировать ускорение (старое поведение),
     * 1 = полная кинематика (учитывать ускорение)
     */
    public static double ACCEL_LEAD_GAIN = 0.6;

    /**
     * При резком торможении: пороговое ускорение (in/s²) выше которого
     * считаем что робот "резко тормозит"
     */
    public static double DECEL_THRESHOLD = 20.0;

    /**
     * Коэффициент демпфирования lead при резком торможении.
     * 0 = полностью убрать lead, 1 = не демпфировать
     */
    public static double DECEL_DAMP = 0.4;

    /** Lookahead для FIELD_TARGET и FIELD_ANGLE режимов */
    public static double STATIC_PREDICTION_TIME = 0.10;

    // Лимиты турели
    public static double MIN_TURRET_ANGLE = -180;
    public static double MAX_TURRET_ANGLE =  180;
    public static double MIN_SERVO_POS    = 0.895;
    public static double MAX_SERVO_POS    = 0.105;

    // Цель (обновляется через setTargetPoint)
    public static double TARGET_X = 35, TARGET_Y = 35;

    public static double tolerance = 0.5;

    // ==================== INTERNAL STATE ====================

    private double angleOffset        = 0;
    private double targetTurretAngle  = 0;   // рассчитанный целевой угол
    private double smoothedOutAngle   = 0;   // сглаженный выходной угол
    private double currentServoAngle  = 0;   // то что реально подаётся на серву
    private double fieldAngleTarget   = 0;
    private boolean firstUpdate       = true;

    // Для телеметрии
    private double lastDistToTarget   = 0;
    private double lastFutureDist     = 0;
    private double lastFlightTime     = 0;
    private double lastAbsAccel       = 0;
    private boolean isDecelerating    = false;
    private double lastPredRobotX     = 0;
    private double lastPredRobotY     = 0;

    // ==================== MODES ====================

    public enum TurretMode {
        FIELD_TARGET,   // Наводка на цель, стоя/медленно (lookahead по скорости)
        FIELD_ANGLE,    // Фиксированный угол относительно поля
        ROBOT_RELATIVE, // Угол относительно робота (ручной)
        MANUAL,         // Полностью ручной
        MOVING_SHOT     // Lead-compensation в движении (итеративный решатель)
    }

    private TurretMode currentMode = TurretMode.FIELD_TARGET;

    // ==================== INITIALIZATION ====================

    public void initialize(HardwareMap hardwareMap, String leftServoName, String rightServoName) {
        turretServoRight = new asmServoEx(hardwareMap.servo.get("rightTurret"));
        turretServoRight.setDirection(Servo.Direction.FORWARD);
        turretServoRight.setPwmRange(400, 2600);

        turretServoLeft = new asmServoEx(hardwareMap.get(Servo.class, leftServoName));
        turretServoLeft.setDirection(Servo.Direction.FORWARD);
        turretServoLeft.setPwmRange(400, 2600);

        globalTimer.reset();
        lastLoopTime = 0;
        lastVelTime  = 0;
        firstUpdate  = true;
    }

    // ==================== VELOCITY INPUT ====================

    /**
     * Вызывать КАЖДЫЙ луп ДО update().
     * Принимает сырые скорости с одометрии, фильтрует, считает ускорение.
     */
    public void setVelocities(double velX, double velY, double angVel) {
        rawVelX   = velX;
        rawVelY   = velY;
        rawAngVel = angVel;

        double now = globalTimer.seconds();
        double dt  = now - lastVelTime;
        lastVelTime = now;

        if (dt > 0 && dt < 0.15) {
            // Сырое ускорение = (новая_сглаженная - старая_сглаженная) / dt
            // Считаем ДО обновления smoothVel, чтобы получить разность
            double rawAccelX = (velX - smoothVelX) / dt;
            double rawAccelY = (velY - smoothVelY) / dt;

            // Сглаживаем ускорение
            smoothAccelX = ACCEL_ALPHA * rawAccelX + (1.0 - ACCEL_ALPHA) * smoothAccelX;
            smoothAccelY = ACCEL_ALPHA * rawAccelY + (1.0 - ACCEL_ALPHA) * smoothAccelY;
        }

        // Сглаживаем скорость
        smoothVelX   = VEL_ALPHA * velX   + (1.0 - VEL_ALPHA) * smoothVelX;
        smoothVelY   = VEL_ALPHA * velY   + (1.0 - VEL_ALPHA) * smoothVelY;
        smoothAngVel = VEL_ALPHA * angVel + (1.0 - VEL_ALPHA) * smoothAngVel;

        // Обнаружение резкого торможения
        lastAbsAccel  = Math.hypot(smoothAccelX, smoothAccelY);
        isDecelerating = lastAbsAccel > DECEL_THRESHOLD;
    }

    // ==================== MAIN UPDATE ====================

    public void update(Pose robotPose) {
        update(robotPose, true);
    }

    public void update(Pose robotPose, boolean isTargeting) {
        this.robotPose = robotPose;

        double now       = globalTimer.seconds();
        double deltaTime = now - lastLoopTime;
        lastLoopTime = now;
        if (deltaTime <= 0 || deltaTime > 0.15) deltaTime = 0.02;

        switch (currentMode) {
            case FIELD_TARGET:   updateFieldTargetMode();   break;
            case FIELD_ANGLE:    updateFieldAngleMode();    break;
            case MOVING_SHOT:    updateMovingShotMode();    break;
            case ROBOT_RELATIVE:
            case MANUAL:
            default:
                break;
        }

        if (isTargeting) {
            applyServoPosition();
        }
    }

    // ==================== SERVO OUTPUT ====================

    private void applyServoPosition() {
        // Инициализация: первый раз прыгаем сразу без сглаживания
        if (firstUpdate) {
            smoothedOutAngle = targetTurretAngle;
            firstUpdate = false;
        } else {
            // EMA по выходному углу — убирает дрожание от шума одометрии
            // Нормализуем разность углов перед сложением, чтобы избежать wrap-around артефактов
            double angleDiff = normalizeAngle(targetTurretAngle - smoothedOutAngle);
            smoothedOutAngle = normalizeAngle(smoothedOutAngle + ANGLE_ALPHA * angleDiff);
        }

        currentServoAngle = smoothedOutAngle;
        double servoPos = angleToServoPosition(smoothedOutAngle + angleOffset);
        turretServoRight.setPosition(servoPos);
        turretServoLeft.setPosition(servoPos);
    }

    // ==================== AIMING MODES ====================

    /**
     * MOVING_SHOT: итеративный решатель компенсации движения.
     *
     * Алгоритм:
     *   1. Начальная оценка времени полёта по текущей дистанции
     *   2. Предсказываем позицию робота через flightTime (с ускорением)
     *   3. Пересчитываем дистанцию от предсказанной позиции до цели
     *   4. Пересчитываем flightTime -> повторяем N раз -> сходимся
     *   5. Считаем угол от финальной предсказанной позиции до цели
     */
    private void updateMovingShotMode() {
        double rx      = robotPose.getX();
        double ry      = robotPose.getY();
        double heading = robotPose.getHeading();

        // Коэффициент демпфирования: если резко тормозим — уменьшаем lead
        double damp = isDecelerating ? DECEL_DAMP : 1.0;

        // Начальная оценка flightTime по прямой дистанции
        double flightTime = clamp(Math.hypot(TARGET_X - rx, TARGET_Y - ry) / BALL_SPEED,
                MIN_FLIGHT_TIME, MAX_FLIGHT_TIME);

        double predRX = rx, predRY = ry, predH = heading;

        // Итеративное уточнение
        for (int i = 0; i < ITERATION_COUNT; i++) {
            double t  = flightTime;
            double t2 = t * t;

            // Кинематика: x(t) = x0 + v*t + 0.5*a*t² (с демпфером на инерцию)
            predRX = rx + smoothVelX * t * damp
                    + 0.5 * smoothAccelX * t2 * damp * ACCEL_LEAD_GAIN;
            predRY = ry + smoothVelY * t * damp
                    + 0.5 * smoothAccelY * t2 * damp * ACCEL_LEAD_GAIN;
            predH  = heading + smoothAngVel * t * damp;

            // Дистанция от предсказанной позиции до цели
            double dist = Math.hypot(TARGET_X - predRX, TARGET_Y - predRY);
            flightTime  = clamp(dist / BALL_SPEED, MIN_FLIGHT_TIME, MAX_FLIGHT_TIME);
        }

        // Финальный вектор прицеливания
        double dx           = TARGET_X - predRX;
        double dy           = TARGET_Y - predRY;
        double absAngle     = Math.atan2(dy, dx);
        double relAngle     = Math.toDegrees(absAngle) - Math.toDegrees(predH);

        // Телеметрия
        lastFlightTime    = flightTime;
        lastDistToTarget  = Math.hypot(TARGET_X - rx, TARGET_Y - ry);
        lastFutureDist    = Math.hypot(dx, dy);
        lastPredRobotX    = predRX;
        lastPredRobotY    = predRY;

        setTargetAngle(normalizeAngle(relAngle));
    }

    /**
     * FIELD_TARGET: простая наводка на цель с lookahead по скорости.
     * Используется когда робот стоит или медленно едет.
     */
    private void updateFieldTargetMode() {
        double predRX = robotPose.getX() + smoothVelX * STATIC_PREDICTION_TIME;
        double predRY = robotPose.getY() + smoothVelY * STATIC_PREDICTION_TIME;
        double predH  = robotPose.getHeading() + smoothAngVel * STATIC_PREDICTION_TIME;

        double dx       = TARGET_X - predRX;
        double dy       = TARGET_Y - predRY;
        double absAngle = Math.atan2(dy, dx);
        double relAngle = Math.toDegrees(absAngle) - Math.toDegrees(predH);

        setTargetAngle(normalizeAngle(relAngle));
    }

    /**
     * FIELD_ANGLE: поддерживать фиксированный угол относительно поля
     * с учётом угловой скорости.
     */
    private void updateFieldAngleMode() {
        double robotHeadingDeg   = Math.toDegrees(robotPose.getHeading());
        double predictedHeadDeg  = robotHeadingDeg + Math.toDegrees(smoothAngVel * STATIC_PREDICTION_TIME);
        double relAngle          = fieldAngleTarget - predictedHeadDeg;
        setTargetAngle(normalizeAngle(relAngle));
    }

    // ==================== MATH UTILS ====================

    private double angleToServoPosition(double angle) {
        double clamped = clamp(angle, MIN_TURRET_ANGLE, MAX_TURRET_ANGLE);
        double t       = (clamped - MIN_TURRET_ANGLE) / (MAX_TURRET_ANGLE - MIN_TURRET_ANGLE);
        return MIN_SERVO_POS + t * (MAX_SERVO_POS - MIN_SERVO_POS);
    }

    private double normalizeAngle(double angle) {
        angle %= 360.0;
        if (angle >  180.0) angle -= 360.0;
        if (angle < -180.0) angle += 360.0;
        return angle;
    }

    private double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

    // ==================== PUBLIC API ====================

    public void setTurretMode(TurretMode mode) {
        if (mode != currentMode) {
            currentMode = mode;
            firstUpdate = true; // сбрасываем сглаживание при смене режима
        }
    }

    public void setTargetAngle(double angle) {
        targetTurretAngle = clamp(angle, MIN_TURRET_ANGLE, MAX_TURRET_ANGLE);
    }

    public void setFieldAngleTarget(double fieldAngle) {
        fieldAngleTarget = fieldAngle;
    }

    public void setFieldAngleTargetAngular(double fieldAngle, double angular) {
        fieldAngleTarget = fieldAngle - Math.toDegrees(angular);
    }

    public void setTargetPoint(double x, double y) {
        TARGET_X = x;
        TARGET_Y = y;
    }

    public void setAngleOffset(double offsetDegrees) {
        angleOffset = offsetDegrees;
    }

    public double getCurrentAngle()  { return currentServoAngle; }
    public double getFutureDistance(){ return lastFutureDist; }
    public double getFlightTime()    { return lastFlightTime; }
    public TurretMode getCurrentMode(){ return currentMode; }
    public Pose getTargetPose()      { return new Pose(TARGET_X, TARGET_Y, 0); }

    public boolean isOnTarget() {
        return Math.abs(normalizeAngle(currentServoAngle - targetTurretAngle)) < tolerance;
    }

    /**
     * Уверенность в прицеле (0..1).
     * Падает при высокой скорости, резком торможении или большом ускорении.
     */
    public double getPredictionConfidence() {
        double speed     = Math.hypot(smoothVelX, smoothVelY);
        double accelNorm = lastAbsAccel / DECEL_THRESHOLD;  // 0..1+
        double speedPenalty = Math.min(1.0, speed * 0.04);
        double accelPenalty = Math.min(1.0, accelNorm * 0.5);
        return Math.max(0.0, 1.0 - speedPenalty - accelPenalty);
    }

    // ==================== TELEMETRY ====================

    public void showTelemetry(Telemetry telemetry) {
        telemetry.addData("[Turret] mode",            currentMode);
        telemetry.addData("[Turret] curr/tgt deg",    String.format("%.1f / %.1f", currentServoAngle, targetTurretAngle));
        telemetry.addData("[Turret] error",           String.format("%.2f", normalizeAngle(targetTurretAngle - currentServoAngle)));
        telemetry.addData("[Turret] on target",       isOnTarget());
        telemetry.addData("[Turret] servo pos",       String.format("%.4f", turretServoRight.getPosition()));
        telemetry.addLine("--- Velocity ---");
        telemetry.addData("[Turret] raw vel X/Y",     String.format("%.2f / %.2f", rawVelX, rawVelY));
        telemetry.addData("[Turret] smooth vel X/Y",  String.format("%.2f / %.2f", smoothVelX, smoothVelY));
        telemetry.addData("[Turret] accel X/Y",       String.format("%.2f / %.2f", smoothAccelX, smoothAccelY));
        telemetry.addData("[Turret] |accel| in/s²",   String.format("%.2f", lastAbsAccel));
        telemetry.addData("[Turret] decelerating",    isDecelerating);
        telemetry.addData("[Turret] angVel deg/s",    String.format("%.2f", Math.toDegrees(smoothAngVel)));
        if (currentMode == TurretMode.MOVING_SHOT) {
            telemetry.addLine("--- Moving Shot ---");
            telemetry.addData("[Turret] flight time ms",  String.format("%.1f", lastFlightTime * 1000));
            telemetry.addData("[Turret] dist to target",  String.format("%.2f in", lastDistToTarget));
            telemetry.addData("[Turret] future dist",     String.format("%.2f in", lastFutureDist));
            telemetry.addData("[Turret] pred robot X/Y",  String.format("%.2f / %.2f", lastPredRobotX, lastPredRobotY));
        }
        telemetry.addData("[Turret] confidence",      String.format("%.0f%%", getPredictionConfidence() * 100));
        telemetry.addData("[Turret] target X/Y",      String.format("%.1f / %.1f", TARGET_X, TARGET_Y));
    }
}