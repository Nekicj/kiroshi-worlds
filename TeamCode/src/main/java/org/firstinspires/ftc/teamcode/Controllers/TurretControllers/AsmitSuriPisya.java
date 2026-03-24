/**
 * @author Nekicj - 27674 Always Kiroshi
 * Advanced turret controller with motion compensation (instant servo positioning)
 */
package org.firstinspires.ftc.teamcode.Controllers.TurretControllers;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Components.asmServoEx;

@Config
public class AsmitSuriPisya {
    private asmServoEx turretServoLeft;
    private asmServoEx turretServoRight;

    private Pose robotPose = new Pose(0, 0, 0);
    private double robotAngularVelocity = 0;
    private double robotLinearVelocityX = 0;
    private double robotLinearVelocityY = 0;

    private double robotLinearAccelX = 0;
    private double robotLinearAccelY = 0;
    private double robotAngularAccel = 0;
    private double prevRobotLinearVelocityX = 0;
    private double prevRobotLinearVelocityY = 0;
    private double prevRobotAngularVelocity = 0;
    private double prevTime = 0;

    private final ElapsedTime loopTimer = new ElapsedTime();
    private double lastLoopTime = 0;

    public static double tolerance = 0.5;

    public static double predictionTime = 0.1;

    public static double MIN_TURRET_ANGLE = -180;
    public static double MAX_TURRET_ANGLE = 180;

    public static double MIN_SERVO_POS = 0.933;
    public static double MAX_SERVO_POS = 0.065;

    public static double TARGET_X = 21.71;
    public static double TARGET_Y = 66.766;

    private double angleOffset = 0;

    public static double artifactSpeedms = 4;
    public static double upperPredictionThreshold = 0.3;
    public static double lowerPredictionThreshold = 0.08;
    public static double accFilter = 0.03; //0.2
    public static double loopIterCounter = 1; //1

    public enum TurretMode {
        FIELD_TARGET,
        FIELD_ANGLE,
        ROBOT_RELATIVE,
        MANUAL,
        MOVING_SHOT
    }

    private TurretMode currentMode = TurretMode.FIELD_TARGET;
    private double targetTurretAngle = 0;
    private double currentServoAngle = 0;
    private double fieldAngleTarget = 0;

    private Gamepad gamepad;

    private double lastDistanceToTarget = 0;
    private double lastFlightTime = 0;
    private double lastPredictedX = 0;
    private double lastPredictedY = 0;

    private int minPwm = 500;
    private int maxPwm = 2500;

    // ==================== INITIALIZATION ====================

    public void initialize(HardwareMap hardwareMap, String leftServoName, String rightServoName) {
        turretServoRight = new asmServoEx(hardwareMap.servo.get(rightServoName));
        turretServoRight.setPwmRange(minPwm,maxPwm);
        turretServoRight.setDirection(Servo.Direction.FORWARD);

        turretServoLeft = new asmServoEx(hardwareMap.servo.get(leftServoName));
        turretServoLeft.setPwmRange(minPwm,maxPwm);
        turretServoLeft.setDirection(Servo.Direction.FORWARD);



        loopTimer.reset();
        lastLoopTime = loopTimer.seconds();
        prevTime = lastLoopTime;
    }

    // ==================== LOOP =========================

    public void update(Pose robotPose) {
        this.robotPose = robotPose;

        double currentTime = loopTimer.seconds();
        double dt = currentTime - prevTime;
        if (dt > 1e-6) {
            double rawAccelX = (robotLinearVelocityX - prevRobotLinearVelocityX) / dt;
            double rawAccelY = (robotLinearVelocityY - prevRobotLinearVelocityY) / dt;
            double rawAngAccel = (robotAngularVelocity - prevRobotAngularVelocity) / dt;

            robotLinearAccelX = accFilter * rawAccelX + (1 - accFilter) * robotLinearAccelX;
            robotLinearAccelY = accFilter * rawAccelY + (1 - accFilter) * robotLinearAccelY;
            robotAngularAccel = accFilter * rawAngAccel + (1 - accFilter) * robotAngularAccel;
        }

        prevRobotLinearVelocityX = robotLinearVelocityX;
        prevRobotLinearVelocityY = robotLinearVelocityY;
        prevRobotAngularVelocity = robotAngularVelocity;
        prevTime = currentTime;

        double deltaTime = currentTime - lastLoopTime;
        lastLoopTime = currentTime;
        if (deltaTime <= 0 || deltaTime > 0.1) deltaTime = 0.02;

        switch (currentMode) {
            case FIELD_TARGET:
                updateFieldTargetMode();
                break;
            case FIELD_ANGLE:
                updateFieldAngleMode();
                break;
            case ROBOT_RELATIVE:
                break;
            case MOVING_SHOT:
                updateMovingShotMode();
                break;
            case MANUAL:
                updateManual(deltaTime);
                break;
        }

        double servoPosition = angleToServoPosition(targetTurretAngle + angleOffset);
        turretServoRight.setPosition(servoPosition);
        turretServoLeft.setPosition(servoPosition);
        currentServoAngle = targetTurretAngle;
    }

    // ==================== AIMING MODES ====================

    private void updateMovingShotMode() {
        double dx = TARGET_X - robotPose.getX();
        double dy = TARGET_Y - robotPose.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        double flightTime = distance / artifactSpeedms;
        flightTime = Math.max(lowerPredictionThreshold, Math.min(flightTime, upperPredictionThreshold));

        double totalAccel = Math.abs(robotLinearAccelX) + Math.abs(robotLinearAccelY);
        if (totalAccel > 2.0) {
            flightTime = Math.min(flightTime * 1.2, upperPredictionThreshold);
        }

        for (int iter = 0; iter < loopIterCounter; iter++) {
            double futureX = robotPose.getX() + robotLinearVelocityX * flightTime
                    + 0.5 * robotLinearAccelX * flightTime * flightTime;
            double futureY = robotPose.getY() + robotLinearVelocityY * flightTime
                    + 0.5 * robotLinearAccelY * flightTime * flightTime;
            double futureHeading = robotPose.getHeading()
                    + robotAngularVelocity * flightTime
                    + 0.5 * robotAngularAccel * flightTime * flightTime;

            double newDx = TARGET_X - futureX;
            double newDy = TARGET_Y - futureY;
            double newDist = Math.sqrt(newDx * newDx + newDy * newDy);
            double newFlightTime = newDist / artifactSpeedms;

            flightTime = Math.max(lowerPredictionThreshold, Math.min(flightTime, newFlightTime));
        }

        double futureX = robotPose.getX() + robotLinearVelocityX * flightTime
                + 0.5 * robotLinearAccelX * flightTime * flightTime;
        double futureY = robotPose.getY() + robotLinearVelocityY * flightTime
                + 0.5 * robotLinearAccelY * flightTime * flightTime;
        double futureHeading = robotPose.getHeading()
                + robotAngularVelocity * flightTime
                + 0.5 * robotAngularAccel * flightTime * flightTime;

        double compTargetX = TARGET_X - (robotLinearVelocityX * flightTime
                + 0.5 * robotLinearAccelX * flightTime * flightTime);
        double compTargetY = TARGET_Y - (robotLinearVelocityY * flightTime
                + 0.5 * robotLinearAccelY * flightTime * flightTime);

        lastPredictedX = compTargetX;
        lastPredictedY = compTargetY;

        double dxComp = compTargetX - futureX;
        double dyComp = compTargetY - futureY;
        double absoluteAngle = Math.atan2(dyComp, dxComp);
        double relativeAngle = Math.toDegrees(absoluteAngle) - Math.toDegrees(futureHeading);

        double angularCompensation = Math.toDegrees(robotAngularVelocity) * flightTime * 0.5
                * (1.0 - 0.2 * Math.min(1.0, distance / 5.0));
        relativeAngle -= angularCompensation;

        setTargetAngle(normalizeAngle(relativeAngle));

        lastDistanceToTarget = distance;
        lastFlightTime = flightTime;
    }

    private void updateFieldAngleMode() {
        double robotHeadingDeg = Math.toDegrees(robotPose.getHeading());
        double predictedHeading = robotHeadingDeg + Math.toDegrees(robotAngularVelocity * predictionTime);
        double relativeAngle = fieldAngleTarget - predictedHeading;
        setTargetAngle(normalizeAngle(relativeAngle));
    }

    private void updateFieldTargetMode() {
        double predictedTargetX = TARGET_X;
        double predictedTargetY = TARGET_Y;

        double predictedRobotX = robotPose.getX() + robotLinearVelocityX * predictionTime;
        double predictedRobotY = robotPose.getY() + robotLinearVelocityY * predictionTime;
        double predictedRobotHeading = robotPose.getHeading() + robotAngularVelocity * predictionTime;

        double dx = predictedTargetX - predictedRobotX;
        double dy = predictedTargetY - predictedRobotY;
        double absoluteAngle = Math.atan2(dy, dx);
        double relativeAngle = Math.toDegrees(absoluteAngle) - Math.toDegrees(predictedRobotHeading);

        setTargetAngle(normalizeAngle(relativeAngle));
    }

    private void updateManual(double deltaTime) {
        if (gamepad != null && Math.abs(gamepad.right_stick_x) > 0.1) {
            double delta = -gamepad.right_stick_x * 200.0 * deltaTime;
            targetTurretAngle += delta;
            targetTurretAngle = Math.max(MIN_TURRET_ANGLE, Math.min(MAX_TURRET_ANGLE, targetTurretAngle));
        }
    }

    // ==================== UTILITIES ====================
    private double angleToServoPosition(double angle) {
        double clampedAngle = Math.max(MIN_TURRET_ANGLE, Math.min(MAX_TURRET_ANGLE, angle));
        double t = (clampedAngle - MIN_TURRET_ANGLE) / (MAX_TURRET_ANGLE - MIN_TURRET_ANGLE);
        return MIN_SERVO_POS + t * (MAX_SERVO_POS - MIN_SERVO_POS);
    }

    private double servoPositionToAngle(double position) {
        double clampedPos = Math.max(MIN_SERVO_POS, Math.min(MAX_SERVO_POS, position));
        double t = (clampedPos - MIN_SERVO_POS) / (MAX_SERVO_POS - MIN_SERVO_POS);
        return MIN_TURRET_ANGLE + t * (MAX_TURRET_ANGLE - MIN_TURRET_ANGLE);
    }

    private double normalizeAngle(double angle) {
        angle %= 360;
        if (angle > 180) angle -= 360;
        if (angle < -180) angle += 360;
        return angle;
    }

    // ==================== PUBLIC METHODS ====================

    public void setVelocities(double robotLinearVelocityX, double robotLinearVelocityY, double robotAngularVelocity) {
        this.robotLinearVelocityX = robotLinearVelocityX;
        this.robotLinearVelocityY = robotLinearVelocityY;
        this.robotAngularVelocity = robotAngularVelocity;
    }

    public void setTurretMode(TurretMode mode) {
        this.currentMode = mode;
    }

    public void setTargetAngle(double angle) {
        this.targetTurretAngle = Math.max(MIN_TURRET_ANGLE, Math.min(MAX_TURRET_ANGLE, angle));
    }

    public void setFieldAngleTarget(double fieldAngle) {
        this.fieldAngleTarget = fieldAngle;
    }

    public void setFieldAngleTargetAngular(double fieldAngle, double angular) {
        this.fieldAngleTarget = fieldAngle - Math.toDegrees(angular);
    }

    public void setTargetPoint(double x, double y) {
        TARGET_X = x;
        TARGET_Y = y;
    }

    public void setGamepad(Gamepad gamepad) {
        this.gamepad = gamepad;
    }

    public double getCurrentAngle() {
        return currentServoAngle;
    }

    public boolean isOnTarget() {
        return Math.abs(currentServoAngle - targetTurretAngle) < tolerance;
    }

    public double getPredictionConfidence() {
        double totalSpeed = Math.sqrt(
                robotLinearVelocityX * robotLinearVelocityX +
                        robotLinearVelocityY * robotLinearVelocityY +
                        robotAngularVelocity * robotAngularVelocity
        );
        return Math.max(0, 1.0 - (totalSpeed * 0.5));
    }

    public TurretMode getCurrentMode() {
        return currentMode;
    }

    public Pose getTargetPose() {
        return new Pose(TARGET_X, TARGET_Y, 0);
    }

    public void setAngleOffset(double offsetDegrees) {
        this.angleOffset = offsetDegrees;
    }

    // ==================== TELEMETRY ====================

    public void showTelemetry(Telemetry telemetry) {
        telemetry.addData("mode", currentMode);
        telemetry.addData("curr/Tgt deg", String.format("%.1f/%.1f", currentServoAngle, targetTurretAngle));
        telemetry.addData("error", targetTurretAngle - currentServoAngle);
        telemetry.addData("on target", isOnTarget());
        telemetry.addData("servo position", turretServoRight.getPosition());
        telemetry.addData("vel X", robotLinearVelocityX);
        telemetry.addData("vel Y", robotLinearVelocityY);
        telemetry.addData("angVel rad/s", robotAngularVelocity);
        telemetry.addData("angVel deg/s", Math.toDegrees(robotAngularVelocity));
        telemetry.addData("accel X", robotLinearAccelX);
        telemetry.addData("accel Y", robotLinearAccelY);
        telemetry.addData("ang accel", robotAngularAccel);
        telemetry.addData("prediction confidence", getPredictionConfidence() * 100);
        telemetry.addData("target: ", TARGET_X + " " + TARGET_Y);
        if (currentMode == TurretMode.MOVING_SHOT) {
            telemetry.addData("flight time", lastFlightTime);
            telemetry.addData("distance", lastDistanceToTarget);
            telemetry.addData("predicted target", String.format("(%.1f,%.1f)", lastPredictedX, lastPredictedY));
        }
    }
}