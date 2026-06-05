/**
 * @author Nekicj - 27674 Kiroshi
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


    public static double VEL_SMOOTH = 1.0;


    public static double LINEAR_LEAD_GAIN = 0.3;


//    public static double[] CALIB_DIST       = {60,    75,    90,    105,   120,   135,   140,   152};
//    public static double[] CALIB_FLIGHTTIME = {0.57,  0.76,  0.72,  0.72,  0.85,  0.93,  0.80,  0.89};

    public static double[] CALIB_DIST       = {60,    75,    90,    105,   152};
    public static double[] CALIB_FLIGHTTIME = {0.64,  0.72,  0.8, 0.89,  0.95};



    // 34.7начало 5.10 конец 5.8
    // 60  начало 1.26 конец 1.83
    // 75  начало 1.19 конец 1.95
    // 90  начало 1.13 конец 1.85
    // 105 начало 0.72 конец 1.44
    // 120 начало 1.11 конец 1.96
    // 135 начало 1.26 конец 2.19
    // 140 начало 0.62 конец 1.42
    // 152 начало 0.93 конец 1.82

    public static double MIN_SERVO_POS = 0.89;
    public static double MAX_SERVO_POS = 0.094;
    public static double TARGET_X      = 35;
    public static double TARGET_Y      = 35;
    public static double tolerance     = 0.5;

    private Pose   robotPose   = new Pose(0, 0, 0);

    private double rawVelX = 0, rawVelY = 0, rawAngVel = 0;

    private double smoothVelX = 0, smoothVelY = 0;

    private double angVelForTelemetry = 0;

    private double ballSpeedInchPerSec = 60.0;

    private double targetAngle   = 0;
    private double outputAngle   = 0;
    private double fieldAngleTgt = 0;
    private boolean firstUpdate  = true;

    private final ElapsedTime timer = new ElapsedTime();
    private double lastVelTime = 0;
    private double dbgFlightTime = 0;
    private double dbgDist       = 0;
    private double dbgPredX      = 0;
    private double dbgPredY      = 0;

    public enum TurretMode {
        FIELD_TARGET,
        FIELD_ANGLE,
        MOVING_SHOT,
        MANUAL
    }

    private TurretMode currentMode = TurretMode.FIELD_TARGET;


    public void initialize(HardwareMap hardwareMap, String leftServoName, String rightServoName) {
        turretServoRight = new asmServoEx(hardwareMap.servo.get("rightTurret"));
        turretServoRight.setDirection(Servo.Direction.FORWARD);
        turretServoRight.setPwmRange(400, 2600);

        turretServoLeft = new asmServoEx(hardwareMap.get(Servo.class, leftServoName));
        turretServoLeft.setDirection(Servo.Direction.FORWARD);
        turretServoLeft.setPwmRange(400, 2600);

        timer.reset();
        lastVelTime = 0;
        firstUpdate = true;
    }


    public void setBallSpeed(double ballSpeed) {
        ballSpeedInchPerSec = ballSpeed;
    }

    public void setCloseVelComp(){
        VEL_SMOOTH = 1;
        LINEAR_LEAD_GAIN = 1;
    }

    public void setFarVelComp(){
        VEL_SMOOTH = 0;
        LINEAR_LEAD_GAIN = 0;
    }

    private double getBallSpeedByDistance(){
        return dbgDist+1;
    }

    public void setVelocities(double velX, double velY, double angVel) {
        rawVelX            = velX;
        rawVelY            = velY;
        rawAngVel          = angVel;
        angVelForTelemetry = angVel;

        double now = timer.seconds();
        double dt  = now - lastVelTime;
        lastVelTime = now;
        if (dt <= 0 || dt > 0.15) dt = 0.02;

        smoothVelX = VEL_SMOOTH * velX + (1.0 - VEL_SMOOTH) * smoothVelX;
        smoothVelY = VEL_SMOOTH * velY + (1.0 - VEL_SMOOTH) * smoothVelY;
    }

    public void update(Pose robotPose) {
        update(robotPose, true);
    }

    public void update(Pose robotPose, boolean applyToServos) {
        this.robotPose = robotPose;

        switch (currentMode) {
            case MOVING_SHOT:  computeMovingShot();  break;
            case FIELD_TARGET: computeFieldTarget(); break;
            case FIELD_ANGLE:  computeFieldAngle();  break;
            default: break;
        }

        if (applyToServos) {
            applyServo();
        }
    }


    private void computeMovingShot() {
        double rx = robotPose.getX();
        double ry = robotPose.getY();
        double h  = robotPose.getHeading();

        double dist = Math.hypot(TARGET_X - rx, TARGET_Y - ry);

        double flightTime = interpolate(CALIB_DIST, CALIB_FLIGHTTIME, dist);

        double predRX = rx, predRY = ry;
        dbgDist       = dist;

        for (int i = 0; i < 3; i++) {
            predRX = rx + smoothVelX * flightTime * LINEAR_LEAD_GAIN;
            predRY = ry + smoothVelY * flightTime * LINEAR_LEAD_GAIN;

            double newDist = Math.hypot(TARGET_X - predRX, TARGET_Y - predRY);
            dbgDist = newDist;
            flightTime = interpolate(CALIB_DIST, CALIB_FLIGHTTIME, newDist);
        }

        double dx            = TARGET_X - predRX;
        double dy            = TARGET_Y - predRY;
        double absoluteAngle = Math.atan2(dy, dx);
        double relativeAngle = Math.toDegrees(absoluteAngle - h);
        dbgFlightTime = flightTime;


        dbgPredX      = predRX;
        dbgPredY      = predRY;

        targetAngle = normalizeAngle(relativeAngle);
    }

    private double interpolate(double[] xs, double[] ys, double x) {
        if (x <= xs[0])                return ys[0];
        if (x >= xs[xs.length - 1])   return ys[ys.length - 1];
        for (int i = 0; i < xs.length - 1; i++) {
            if (x >= xs[i] && x <= xs[i + 1]) {
                double t = (x - xs[i]) / (xs[i + 1] - xs[i]);
                return ys[i] + t * (ys[i + 1] - ys[i]);
            }
        }
        return ys[0];
    }

    private void computeFieldTarget() {
        double dx        = TARGET_X - robotPose.getX();
        double dy        = TARGET_Y - robotPose.getY();
        double absAngle  = Math.atan2(dy, dx);
        double relAngle  = Math.toDegrees(absAngle - robotPose.getHeading());

        dbgDist     = Math.hypot(dx, dy);
        targetAngle = normalizeAngle(relAngle);
    }

    private void computeFieldAngle() {
        double robotDeg = Math.toDegrees(robotPose.getHeading());
        targetAngle = normalizeAngle(fieldAngleTgt - robotDeg);
    }

    private void applyServo() {
        if (firstUpdate) {
            outputAngle = targetAngle;
            firstUpdate = false;
        } else {
            double diff = normalizeAngle(targetAngle - outputAngle);
            outputAngle = normalizeAngle(outputAngle + diff);
        }

        double servoPos = angleToServoPos(outputAngle);
        turretServoRight.setPosition(servoPos);
        turretServoLeft.setPosition(servoPos);
    }

    private double angleToServoPos(double angleDeg) {
        double clamped = clamp(angleDeg, -180, 180);
        double t = (clamped + 180.0) / 360.0;
        return MIN_SERVO_POS + t * (MAX_SERVO_POS - MIN_SERVO_POS);
    }

    private double normalizeAngle(double deg) {
        deg %= 360.0;
        if (deg >  180.0) deg -= 360.0;
        if (deg < -180.0) deg += 360.0;
        return deg;
    }

    private double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public void setTurretMode(TurretMode mode) {
        if (mode != currentMode) {
            currentMode = mode;
            firstUpdate = true;
        }
    }

    public void setTargetPoint(double x, double y)  { TARGET_X = x; TARGET_Y = y; }
    public void setFieldAngleTarget(double deg)      { fieldAngleTgt = deg; }

    public void setFieldAngleTargetAngular(double fieldAngle, double angular) {
        fieldAngleTgt = fieldAngle - Math.toDegrees(angular);
    }

    public TurretMode getCurrentMode()  { return currentMode; }
    public double getCurrentAngle()     { return outputAngle; }
    public double getFutureDistance()   { return dbgDist; }
    public double getFlightTime()       { return dbgFlightTime; }
    public Pose   getTargetPose()       { return new Pose(TARGET_X, TARGET_Y, 0); }

    public boolean isOnTarget() {
        return Math.abs(normalizeAngle(outputAngle - targetAngle)) < tolerance;
    }


    public void showTelemetry(Telemetry telemetry) {
        telemetry.addLine("════ TURRET ═══");
        telemetry.addData("mode",            currentMode);
        telemetry.addData("output angle",    String.format("%.1f°", outputAngle));
        telemetry.addData("target angle",    String.format("%.1f°", targetAngle));
        telemetry.addData("error",           String.format("%.2f°", normalizeAngle(targetAngle - outputAngle)));
        telemetry.addData("on target",       isOnTarget() ? "YES ✓" : "NO");
        telemetry.addData("ball speed",      String.format("%.1f in/s", ballSpeedInchPerSec));
        telemetry.addLine("── Velocity (from Pinpoint) ──");
        telemetry.addData("vel X/Y (in/s)",  String.format("%.2f / %.2f", rawVelX, rawVelY));
        telemetry.addData("smooth vel X/Y",  String.format("%.2f / %.2f", smoothVelX, smoothVelY));
        telemetry.addData("angVel (deg/s)",  String.format("%.2f", Math.toDegrees(angVelForTelemetry)));
        telemetry.addData("heading (deg)",   String.format("%.2f", Math.toDegrees(robotPose.getHeading())));
        if (currentMode == TurretMode.MOVING_SHOT) {
            telemetry.addLine("── Moving Shot ──");
            telemetry.addData("dist to target", String.format("%.1f in", dbgDist));
            telemetry.addData("flight time",    String.format("%.1f ms", dbgFlightTime * 1000));
            telemetry.addData("predicted pos",  String.format("(%.1f, %.1f)", dbgPredX, dbgPredY));
            telemetry.addData("lead X/Y",       String.format("%.2f / %.2f in",
                    dbgPredX - robotPose.getX(), dbgPredY - robotPose.getY()));
        }
        telemetry.addData("servo pos",       String.format("%.4f", turretServoRight.getPosition()));
    }
}