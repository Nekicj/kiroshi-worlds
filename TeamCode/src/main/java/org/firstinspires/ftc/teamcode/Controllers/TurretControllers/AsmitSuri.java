/**
 * @author Nekicj - 27674 Always Kiroshi
 * Turret controller for servo – no Limelight
 */

package org.firstinspires.ftc.teamcode.Controllers.TurretControllers;

import android.net.wifi.aware.PublishConfig;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Components.asmServoEx;

import java.security.PublicKey;

@Config
public class AsmitSuri {

    private asmServoEx turretServoLeft;
    private asmServoEx turretServoRight;
//beka gay
    private Pose robotPose = new Pose(0, 0, 0);
    private double robotAngularVelocity = 0;
    private double robotLinearVelocityX = 0;
    private double robotLinearVelocityY = 0;

    private final ElapsedTime loopTimer = new ElapsedTime();
    private double lastLoopTime = 0;

    public static double tolerance = 0.5;

    public static double predictionTime = 0.1;

    public static double angularCompensationGain = 0.8;
    public static double linearCompensationGain = 1.5;

    public static double MIN_TURRET_ANGLE = -180, MAX_TURRET_ANGLE = 180;
    public static double MIN_SERVO_POS = 0.895;
    public static double MAX_SERVO_POS = 0.105;
    public static double TARGET_X = 35, TARGET_Y = 35;

    private double angleOffset = 0;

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
    private double lastFutureDistance = 0;
    private double lastFlightTime = 0;
    private double lstPrX = 0;
    private double lstPrY = 0;

    public static double MS_OCHSPEED = 4;
    public static double MAX_PREDICTION_TIME = 0.3;
    public static double MIN_PREDICTION_TIME = 0.08;

    // ==================== INITIALIZATION ====================

    public void initialize(HardwareMap hardwareMap, String leftServoName,String rightServoName) {
        turretServoRight = new asmServoEx(hardwareMap.servo.get("rightTurret"));
        turretServoRight.setDirection(Servo.Direction.FORWARD);
        turretServoRight.setPwmRange(400,2600);
        turretServoRight.setDirection(Servo.Direction.FORWARD);

        turretServoLeft = new asmServoEx(hardwareMap.get(Servo.class, leftServoName));
        turretServoLeft.setDirection(Servo.Direction.FORWARD);
        turretServoLeft.setPwmRange(400,2600);
        turretServoLeft.setDirection(Servo.Direction.FORWARD);

        loopTimer.reset();
        lastLoopTime = loopTimer.seconds();
    }

    // ==================== MAIN LOOP ====================

    public void update(Pose robotPose){
        update(robotPose,true);
    }

    public void update(Pose robotPose,boolean isTargeting ) {
        this.robotPose = robotPose;

        double currentTime = loopTimer.seconds();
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
        }
        if(isTargeting){
            updateServoPosition(deltaTime);
        }
    }

    private void updateServoPosition(double deltaTime) {
//        double maxDelta = SERVO_MAX_SPEED * deltaTime;
//        double error = targetTurretAngle - currentServoAngle;
//
//        if (Math.abs(error) > maxDelta) {
//            currentServoAngle += Math.signum(error) * maxDelta;
//        } else {
//            currentServoAngle = targetTurretAngle;
//        }

        currentServoAngle = targetTurretAngle;
        double servoPosition = angleToServoPosition(targetTurretAngle + angleOffset);

        turretServoRight.setPosition(servoPosition);
        turretServoLeft.setPosition(servoPosition);
    }

    // ==================== AIMING MODES ====================

    private void updateMovingShotMode() {
        double dx = TARGET_X - robotPose.getX();
        double dy = TARGET_Y - robotPose.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        double flightTime = distance / MS_OCHSPEED;
        flightTime = Math.max(MIN_PREDICTION_TIME, Math.min(flightTime, MAX_PREDICTION_TIME));

        lastDistanceToTarget = distance;
        lastFlightTime = flightTime;

        double futureTargetX = TARGET_X;
        double futureTargetY = TARGET_Y;

        double futureRobotX = robotPose.getX() + robotLinearVelocityX * flightTime;
        double futureRobotY = robotPose.getY() + robotLinearVelocityY * flightTime;
        double futureRobotHeading = robotPose.getHeading() + robotAngularVelocity * flightTime;

        double compensatedTargetX = futureTargetX - (robotLinearVelocityX * flightTime);
        double compensatedTargetY = futureTargetY - (robotLinearVelocityY * flightTime);

        lstPrX = compensatedTargetX;
        lstPrY = compensatedTargetY;

        double dxComp = compensatedTargetX - futureRobotX;
        double dyComp = compensatedTargetY - futureRobotY;
        double absoluteAngle = Math.atan2(dyComp, dxComp);
        double relativeAngle = Math.toDegrees(absoluteAngle) - Math.toDegrees(futureRobotHeading);

        double angularCompensation = Math.toDegrees(robotAngularVelocity) * flightTime * 0.5;
        relativeAngle += angularCompensation;

        double futureDx = TARGET_X - futureRobotX;
        double futureDy = TARGET_Y - futureRobotY;
        lastFutureDistance = Math.sqrt(futureDx * futureDx + futureDy * futureDy);
        lastFlightTime = flightTime;

        setTargetAngle(normalizeAngle(relativeAngle));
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

    public double getFutureDistance() { return lastFutureDistance; }
    public double getFlightTime() { return lastFlightTime; }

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

    public Pose getTargetPose(){
        return new Pose(TARGET_X,TARGET_Y,0);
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
        telemetry.addData("prediction confidence", getPredictionConfidence() * 100);
        telemetry.addData("target: ", TARGET_X + " " + TARGET_Y);
        if (currentMode == TurretMode.MOVING_SHOT) {
            telemetry.addData("flight time", lastFlightTime);
            telemetry.addData("distance", lastDistanceToTarget);
        }
    }
}