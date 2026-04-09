package org.firstinspires.ftc.teamcode.Utils.Components;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class asmConfig {

    public static double angleMaxpos = 0.6;
    public static double angleMinpos = 0.02;

    public static double transferSpeed = 0.6;

    public static Pose targetGoalRedAuto = new Pose(59.4,10.69,0);
    public static Pose targetGoalBlueAuto = new Pose(59.4,-10.69,0);

    public static Pose targetResetRedAuto = new Pose(46.28,-47.02,0);
    public static Pose targetResetBlueAuto = new Pose(46.28,47.02,0);

    public static boolean isBlue = true;

    public static double motorVelocityClose = 1200;


    public static double motorOffsetClose = 50;

    public static double motorVelocityLong = 1570;
    public static double motorOffsetLong = 50;

    public static double targetTurretLongFieldCentric = 69;
    public static double targetTurretCloseFieldCentric = 43;

    public static double targetTurretCloseFieldCentricAuto = 52;

    public static double targetTurretLongFieldCentricBlue = -69;
    public static double targetTurretCloseFieldCentricBlue = -43;
}
