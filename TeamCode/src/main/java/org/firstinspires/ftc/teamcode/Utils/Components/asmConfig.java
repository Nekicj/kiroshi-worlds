package org.firstinspires.ftc.teamcode.Utils.Components;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class asmConfig {

    public static double angleMaxpos = 0.8;
    public static double angleMinpos = 0.31;

    public static double transferSpeed = 0.67;

    public static Pose targetGoalRedAuto = new Pose(57,9,0);
    public static Pose targetGoalBlueAuto = new Pose(57,-9,0);

    public static Pose targetResetRedAuto = new Pose(48.28,-46.02,0);
    public static Pose targetResetBlueAuto = new Pose(48.28,46.02,0);

    public static boolean isBlue = true;

    public static double motorVelocityClose = 1500;


    public static double motorOffsetClose = 50;

    public static double motorVelocityLong = 1550;
    public static double motorOffsetLong = 50;

    public static double targetTurretLongFieldCentric = 69;
    public static double targetTurretCloseFieldCentric = 39;

    public static double targetTurretCloseFieldCentricAuto = 52;

    public static double targetTurretLongFieldCentricBlue = -69;
    public static double targetTurretCloseFieldCentricBlue = -39;
}
