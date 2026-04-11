package org.firstinspires.ftc.teamcode.Utils.Components;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class asmConfig {

    public static double angleMaxpos = 0.67;
    public static double angleMinpos = 0.185;

    public static double transferSpeed = 0.67;
    public static double transferSpeedLong = 0.67;

    public static Pose targetGoalRedAuto = new Pose(55.5,8.66,0);
    public static Pose targetGoalBlueAuto = new Pose(55.5,-8.66,0);

    public static Pose targetResetRedAuto = new Pose(45.69,-46.11,0);
    public static Pose targetResetBlueAuto = new Pose(45.69,46.11,0);





    public static Pose targetGoalRedAutoFar = new Pose(53.3,9.298,0);
    public static Pose targetGoalBlueAutoFar = new Pose(53.3,-9.298,0);

    public static Pose targetResetRedAutoFar = new Pose(46.3,-46.83,0);
    public static Pose targetResetBlueAutoFar = new Pose(46.3,46.83,0);

    public static boolean isBlue = true;

    public static double motorVelocityClose = 1150;


    public static double motorOffsetClose = 50;

    public static double motorVelocityLong = 1530;
    public static double motorOffsetLong = 50;

    public static double targetTurretLongFieldCentric = 69;
    public static double targetTurretCloseFieldCentric = 43;

    public static double targetTurretCloseFieldCentricAuto = 52;

    public static double targetTurretLongFieldCentricBlue = -69;
    public static double targetTurretCloseFieldCentricBlue = -43;
}
