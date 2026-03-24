package org.firstinspires.ftc.teamcode.Utils.Components;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class asmConfig {

    public static double angleMaxpos = 0.8;
    public static double angleMinpos = 0.31;

    public static double transferSpeed = 0.8;


    // CLOSE ========================================
    public static double targetGoalXBlueClose = -76.7;
    public static double targetGoalYBlueClose = 0;
    public static double targetGoalXRedClose = -76.7;
    public static double targetGoalYRedClose = 0;

    public static Pose targetGoalRedAuto = new Pose(35,35,0);
    public static Pose targetGoalBlueAuto = new Pose(35,-35,0);


    // LONG =========================================

    public static double targetGoalXBlueLong = -126.55;
    public static double targetGoalYBlueLong = 0;

    public static double targetGoalXRedLong = 126.55;
    public static double targetGoalYRedLong = 0;



    public static double headingAfterAuto = 0;

    public static boolean isBlue = true;

    public static double motorVelocityClose = 1500;


    public static double motorOffsetClose = 50;

    public static double motorVelocityLong = 1550;
    public static double motorOffsetLong = 50;

    public static double distanceToVeryClose = 15;


    public static double motorVelocityVeryClose = 1000;
    public static double MotorOffsetVeryClose = 50;

//    public static double motorVelocityLong = 1850;
//    public static double motorOffsetLong = 50;

    public static double targetTurretLongFieldCentric = 69;
    public static double targetTurretCloseFieldCentric = 39;

    public static double targetTurretCloseFieldCentricAuto = 52;

    public static double targetTurretLongFieldCentricBlue = -69;
    public static double targetTurretCloseFieldCentricBlue = -39;
}
