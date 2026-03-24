package org.firstinspires.ftc.teamcode.Kotak.GyroPID;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class SimpleShooterCalculator {


    public static class ShotParameters {
        public double flywheelSpeed;
        public double hoodAngle;
        public double turretOffset;

        public ShotParameters(double flywheelSpeed, double hoodAngle, double turretOffset) {
            this.flywheelSpeed = flywheelSpeed;
            this.hoodAngle = hoodAngle;
            this.turretOffset = turretOffset;
        }
    }
    public static double MIN_DISTANCE = 10;    // min distance
    public static double MAX_DISTANCE = 120;   // max distance

    public static double MIN_DISTANCE_RPM = 1500;  // min rpm at nearest triangle
    public static double MAX_DISTANCE_RPM = 2800;  // max rpm at nearest triangle

                            // [0,1] asmservo
    public static double MIN_DISTANCE_HOOD = 0.3;    // min servo hood angle
    public static double MAX_DISTANCE_HOOD = 0.6;    // max servo hood angle

    public static double VELOCITY_COMPENSATION_RPM = 50;  // RPM на 1 дюйм/сек скорости
    public static double VELOCITY_COMPENSATION_ANGLE = 0.01; // угол на 1 дюйм/сек

    // =============================================================================================

    public static ShotParameters calculateSimple(Pose robotPose, Pose targetPos) {
        //distance
        double dx = targetPos.getX() - robotPose.getX();
        double dy = targetPos.getY() - robotPose.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        double normalized = (distance - MIN_DISTANCE) / (MAX_DISTANCE - MIN_DISTANCE);
        normalized = Math.max(0, Math.min(1, normalized));

        double flywheelRPM = MIN_DISTANCE_RPM +
                (MAX_DISTANCE_RPM - MIN_DISTANCE_RPM) * normalized;

        double hoodPos = MIN_DISTANCE_HOOD +
                (MAX_DISTANCE_HOOD - MIN_DISTANCE_HOOD) * normalized;

        double turretOffset = 0;

        return new ShotParameters(flywheelRPM, hoodPos, turretOffset);
    }

    public static ShotParameters calculateWithVelocity(
            Pose robotPose,
            double robotVelX,
            double robotVelY,
            Pose targetPos) {

        ShotParameters base = calculateSimple(robotPose, targetPos);

        double dx = targetPos.getX() - robotPose.getX();
        double dy = targetPos.getY() - robotPose.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        double ux = dx / distance;
        double uy = dy / distance;

        double v_parallel = robotVelX * ux + robotVelY * uy;

        double rpmCorrection = -v_parallel * VELOCITY_COMPENSATION_RPM;
        double correctedRPM = base.flywheelSpeed + rpmCorrection;

        double angleCorrection = -v_parallel * VELOCITY_COMPENSATION_ANGLE;
        double correctedHood = base.hoodAngle + angleCorrection;

        correctedRPM = Math.max(MIN_DISTANCE_RPM, Math.min(MAX_DISTANCE_RPM, correctedRPM));
        correctedHood = Math.max(MIN_DISTANCE_HOOD, Math.min(MAX_DISTANCE_HOOD, correctedHood));

        return new ShotParameters(correctedRPM, correctedHood, base.turretOffset);
    }

    public static double calculateTurretOffset(
            Pose robotPose,
            double robotVelX,
            double robotVelY,
            Pose targetPos,
            double flywheelRPM) {

        double dx = targetPos.getX() - robotPose.getX();
        double dy = targetPos.getY() - robotPose.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        double ux = dx / distance;
        double uy = dy / distance;

        double v_perpendicular = -robotVelX * uy + robotVelY * ux;

        double ballSpeed = (flywheelRPM / 2000.0) * 787;

        if (ballSpeed < 100) ballSpeed = 100;

        double flightTime = distance / ballSpeed;

        double lateralDisplacement = v_perpendicular * flightTime;

        double offsetRad = Math.atan2(lateralDisplacement, distance);
        double offsetDeg = Math.toDegrees(offsetRad);

        offsetDeg = Math.max(-30, Math.min(30, offsetDeg));

        return offsetDeg;
    }
}