package org.firstinspires.ftc.teamcode.Kotak.GyroPID;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Components.asmConfig;
import org.firstinspires.ftc.teamcode.Utils.Components.asmServo;

@Config
public class ShooterControllerPIDVSA {
    private DcMotorEx shooterMotorLeft;
    private DcMotorEx shooterMotorRight;
    private asmServo hoodServo = null;
    private VoltageSensor voltageSensor;

    public static double kS = 1.1;    // Volts - static friction
    public static double kV = 0.0043;  // Volts per RPM - velocity constant
    public static double kA = 0.0003;  // Volts per RPM/s - acceleration constant
    public static double kP = 0.02;
    public static double kI = 0;
    public static double kD = 0.0006;

    private double targetVelocityRPM = 0;
    private double targetHoodAngle = 0.4; // 0-1
    private double lastError = 0;
    private double integral = 0;
    private double lastVelocity = 0;
    private long lastTime = 0;
    private static final double NOMINAL_VOLTAGE = 12.5;


    public static double minHoodPos = 0.08;
    public static double maxHoodPos = 0.88;
    public static double defaultHoodPos = 0.39;
    @Config
    public static class ShooterCalculatorConfig {
        public static double MIN_DISTANCE = 10;    // min distance
        public static double MAX_DISTANCE = 120;   // max distance

        public static double MIN_DISTANCE_RPM = 1500;
        public static double MAX_DISTANCE_RPM = 2800;

        public static double MIN_DISTANCE_HOOD = 0.3;
        public static double MAX_DISTANCE_HOOD = 0.6;

        public static double VELOCITY_COMPENSATION_RPM = 50;
        public static double VELOCITY_COMPENSATION_ANGLE = 0.01;

        public static double BALL_SPEED_BASE = 787;
        public static double MIN_BALL_SPEED = 100;
        public static double MAX_TURRET_OFFSET = 30;
    }

    public void initialize(HardwareMap hardwareMap, String shooterMotorLeftName,
                           String shooterMotorRightName, String hoodServoName) {
        shooterMotorLeft = hardwareMap.get(DcMotorEx.class, shooterMotorLeftName);
        shooterMotorRight = hardwareMap.get(DcMotorEx.class, shooterMotorRightName);

        hoodServo = new asmServo(hoodServoName, hardwareMap,
                asmConfig.angleMaxpos, asmConfig.angleMinpos,
                defaultHoodPos, Servo.Direction.REVERSE);

        voltageSensor = hardwareMap.voltageSensor.iterator().next();

        shooterMotorLeft.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        shooterMotorRight.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        shooterMotorRight.setDirection(DcMotorEx.Direction.REVERSE);
        shooterMotorLeft.setDirection(DcMotorSimple.Direction.FORWARD);

        setHoodAngle(defaultHoodPos);

        lastTime = System.nanoTime();
    }


    public static ShotParameters calculateSimple(Pose robotPose, Pose targetPos) {
        double dx = targetPos.getX() - robotPose.getX();
        double dy = targetPos.getY() - robotPose.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        double normalized = normalizeDistance(distance);

        double flywheelRPM = interpolate(
                normalized,
                ShooterCalculatorConfig.MIN_DISTANCE_RPM,
                ShooterCalculatorConfig.MAX_DISTANCE_RPM
        );

        double hoodPos = interpolate(
                normalized,
                ShooterCalculatorConfig.MIN_DISTANCE_HOOD,
                ShooterCalculatorConfig.MAX_DISTANCE_HOOD
        );

        return new ShotParameters(flywheelRPM, hoodPos, 0);
    }

    public static ShotParameters calculateWithVelocity(Pose robotPose, double robotVelX,
                                                       double robotVelY, Pose targetPos) {
        ShotParameters base = calculateSimple(robotPose, targetPos);

        double dx = targetPos.getX() - robotPose.getX();
        double dy = targetPos.getY() - robotPose.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 0.1) return base;

        double ux = dx / distance;
        double uy = dy / distance;

        double vParallel = robotVelX * ux + robotVelY * uy;

        double rpmCorrection = -vParallel * ShooterCalculatorConfig.VELOCITY_COMPENSATION_RPM;
        double correctedRPM = base.flywheelSpeed + rpmCorrection;

        double angleCorrection = -vParallel * ShooterCalculatorConfig.VELOCITY_COMPENSATION_ANGLE;
        double correctedHood = base.hoodAngle + angleCorrection;

        correctedRPM = constrainRPM(correctedRPM);
        correctedHood = constrainHoodPos(correctedHood);

        return new ShotParameters(correctedRPM, correctedHood, base.turretOffset);
    }

    public static double calculateTurretOffset(Pose robotPose, double robotVelX, double robotVelY,
                                               Pose targetPos, double flywheelRPM) {
        double dx = targetPos.getX() - robotPose.getX();
        double dy = targetPos.getY() - robotPose.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 0.1) return 0;

        double ux = dx / distance;
        double uy = dy / distance;

        double vPerpendicular = -robotVelX * uy + robotVelY * ux;

        double ballSpeed = (flywheelRPM / 2000.0) * ShooterCalculatorConfig.BALL_SPEED_BASE;
        ballSpeed = Math.max(ballSpeed, ShooterCalculatorConfig.MIN_BALL_SPEED);

        double flightTime = distance / ballSpeed;

        double lateralDisplacement = vPerpendicular * flightTime;

        double offsetRad = Math.atan2(lateralDisplacement, distance);
        double offsetDeg = Math.toDegrees(offsetRad);

        return constrainTurretOffset(offsetDeg);
    }

    private static double normalizeDistance(double distance) {
        double normalized = (distance - ShooterCalculatorConfig.MIN_DISTANCE) /
                (ShooterCalculatorConfig.MAX_DISTANCE - ShooterCalculatorConfig.MIN_DISTANCE);
        return Math.max(0, Math.min(1, normalized));
    }

    private static double interpolate(double t, double min, double max) {
        return min + (max - min) * t;
    }

    private static double constrainRPM(double rpm) {
        double min = Math.min(ShooterCalculatorConfig.MIN_DISTANCE_RPM,
                ShooterCalculatorConfig.MAX_DISTANCE_RPM);
        double max = Math.max(ShooterCalculatorConfig.MIN_DISTANCE_RPM,
                ShooterCalculatorConfig.MAX_DISTANCE_RPM);
        return Math.max(min, Math.min(max, rpm));
    }

    private static double constrainHoodPos(double pos) {
        return Math.max(0, Math.min(1, pos));
    }

    private static double constrainTurretOffset(double offset) {
        return Math.max(-ShooterCalculatorConfig.MAX_TURRET_OFFSET,
                Math.min(ShooterCalculatorConfig.MAX_TURRET_OFFSET, offset));
    }

    public void setShooterVelocity(double targetRPM) {
        this.targetVelocityRPM = targetRPM;
    }


    public void setHoodAngle(double angle) {
        this.targetHoodAngle = Math.max(minHoodPos, Math.min(maxHoodPos, angle));
        hoodServo.setPositionPerc(targetHoodAngle);
    }

    public void setShooterParameters(double rpm, double hoodAngle) {
        setShooterVelocity(rpm);
        setHoodAngle(hoodAngle);
    }


    public void update() {
        updateFlywheel();
    }

    private void updateFlywheel() {
        if (targetVelocityRPM == 0) {
            shooterMotorLeft.setPower(0);
            shooterMotorRight.setPower(0);
            integral = 0;
            lastError = 0;
            return;
        }

        long currentTime = System.nanoTime();
        double dt = (currentTime - lastTime) * 1e-9;
        lastTime = currentTime;

        double currentVelocity = shooterMotorLeft.getVelocity();
        double acceleration = (currentVelocity - lastVelocity) / dt;
        lastVelocity = currentVelocity;

        double currentVoltage = voltageSensor.getVoltage();

        double feedforwardVoltage = kS * Math.signum(targetVelocityRPM) +
                kV * targetVelocityRPM +
                kA * acceleration;

        // PID
        double error = targetVelocityRPM - currentVelocity;
        integral += error * dt;
        double derivative = (error - lastError) / dt;
        lastError = error;

        double pidVoltage = kP * error + kI * integral + kD * derivative;

        double totalVoltage = feedforwardVoltage + pidVoltage;

        double power = totalVoltage / currentVoltage;
        power = Math.max(-1.0, Math.min(1.0, power));

        shooterMotorLeft.setPower(power);
        shooterMotorRight.setPower(power);
    }

    public boolean isReadyToShoot(double tolerance) {
        if (targetVelocityRPM == 0) return false;
        double currentVelocity = shooterMotorLeft.getVelocity();
        return Math.abs(currentVelocity - targetVelocityRPM) < tolerance;
    }

    public boolean checkVelocity(double targetVelocity, double offset) {
        double currentVelocity = shooterMotorLeft.getVelocity();
        return Math.abs(currentVelocity) >= Math.abs(targetVelocity - offset);
    }
    public void showTelemetry(Telemetry telemetry) {
        double currentVelocity = shooterMotorLeft.getVelocity();
        double currentVoltage = voltageSensor.getVoltage();

        telemetry.addLine("=== Shooter Controller ===");
        telemetry.addData("Target RPM", "%.1f", targetVelocityRPM);
        telemetry.addData("Current RPM", "%.1f", currentVelocity);
        telemetry.addData("Error RPM", "%.1f", targetVelocityRPM - currentVelocity);
        telemetry.addData("Target Hood", "%.3f", targetHoodAngle);
        telemetry.addData("Battery", "%.2fV", currentVoltage);
        telemetry.addData("Ready to Shoot", isReadyToShoot(50) ? "YES" : "NO");
        telemetry.addData("Left Power", "%.3f", shooterMotorLeft.getPower());
        telemetry.addData("Right Power", "%.3f", shooterMotorRight.getPower());
    }


    public static class ShotParameters {
        public double flywheelSpeed;
        public double hoodAngle;
        public double turretOffset;

        public ShotParameters(double flywheelSpeed, double hoodAngle, double turretOffset) {
            this.flywheelSpeed = flywheelSpeed;
            this.hoodAngle = hoodAngle;
            this.turretOffset = turretOffset;
        }

        @Override
        public String toString() {
            return String.format("RPM: %.0f, Hood: %.3f, Offset: %.1f°",
                    flywheelSpeed, hoodAngle, turretOffset);
        }
    }


    public double getCurrentVelocity() {
        return shooterMotorLeft.getVelocity();
    }

    public double getTargetVelocity() {
        return targetVelocityRPM;
    }

    public double getCurrentHoodAngle() {
        return targetHoodAngle;
    }

    public double getVoltage() {
        return voltageSensor.getVoltage();
    }
}





//public static double FLIGHT_TIME_CONSTANT = 0.5;
//
//public static double calculateTurretOffsetSimple(
//        Pose robotPose, double robotVelX, double robotVelY,
//        Pose targetPos) {
//
//    double dx = targetPos.getX() - robotPose.getX();
//    double dy = targetPos.getY() - robotPose.getY();
//    double distance = Math.sqrt(dx * dx + dy * dy);
//
//    if (distance < 0.1) return 0;
//
//    double ux = dx / distance;
//    double uy = dy / distance;
//
//    double vPerpendicular = -robotVelX * uy + robotVelY * ux;
//
//    double flightTime = distance * 0.005;
//
//    double lateralDisplacement = vPerpendicular * flightTime;
//
//    double offsetRad = Math.atan2(lateralDisplacement, distance);
//    return Math.toDegrees(offsetRad);
//}



//public static double calculateTurretOffsetSimple(
//        Pose robotPose, double robotVelX, double robotVelY,
//        Pose targetPos) {
//
//    double dx = targetPos.getX() - robotPose.getX();
//    double dy = targetPos.getY() - robotPose.getY();
//    double distance = Math.sqrt(dx * dx + dy * dy);
//
//    if (distance < 0.1) return 0;
//
//    double ux = dx / distance;
//    double uy = dy / distance;
//
//    double vPerpendicular = -robotVelX * uy + robotVelY * ux;
//
//    double k = 0.1;
//    double offsetDeg = vPerpendicular * k;
//
//    return Math.max(-30, Math.min(30, offsetDeg));
//}