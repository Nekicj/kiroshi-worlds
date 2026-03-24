//// ((((((((((((((((((
//// panheya x kap
//// ;(
//
//package org.firstinspires.ftc.teamcode.OpModes.Autonomous;
//
//import com.acmerobotics.dashboard.config.Config;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.geometry.BezierCurve;
//import com.pedropathing.geometry.BezierLine;
//import com.pedropathing.geometry.Pose;
//import com.pedropathing.paths.PathChain;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//import org.firstinspires.ftc.teamcode.Controllers.Niggantroller;
//import org.firstinspires.ftc.teamcode.Controllers.ShooterControllerPIDVSA;
//import org.firstinspires.ftc.teamcode.Controllers.TurretControllers.TurretControllerLLHeadTrack;
//import org.firstinspires.ftc.teamcode.OpModes.TeleOp.hzOp;
//import org.firstinspires.ftc.teamcode.Utils.amConfig;
//import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
//
//@Config
//@Autonomous(name= "GOONING ALLIANCE",group = "1")
//public class Auto21Panheya extends OpMode {
//    private enum PathStates{
//        START(new Pose(0, 72, 0)),
//
//        TO_SCORE_1(new Pose(0,0,0)),
//        SCORE_1(new Pose(0,0,0)),
//
//        TO_SCORE_2(new Pose(0,0,0)),
//        START2_TO_FINAL2(new Pose(0,0,0)),
//        SCORE_2(new Pose(0,0,0)),
//
//
//
//        TO_GATE_OPEN_1(new Pose(0,0,0)),
//        GATE_WAIT_1(new Pose(0,0,0)),
//        GATE_WAIT_TAKE_1(new Pose(0,0,0)),
//        GATE_TAKE_CURVA(new Pose(0,0,0)),
//
//        TO_SCORE_3(new Pose(0,0,0)),
//        SCORE_3(new Pose(0,0,0)),
//
//        TO_GATE_OPEN_2(new Pose(0,0,0)),
//        GATE_WAIT_TAKE_2(new Pose(0,0,0)),
//        GATE_TAKE_CURVA_3(new Pose(0,0,0)),
//
//        TO_SCORE_4(new Pose(0,0,0)),
//        SCORE_4(new Pose(0,0,0)),
//
//        TO_TAKE_4(new Pose(0,0,0)),
//
//        GATE_TAKE_CURVA_2(new Pose(0,0,0)),
//
//        GATE_WAIT_2(new Pose(0,0,0)),
//
//        TO_SCORE_5(new Pose(0,0,0)),
//        SCORE_5(new Pose(0,0,0)),
//
//
//        GATE_WAIT_3(new Pose(0,0,0)),
//
//        TO_GATE_OPEN_3(new Pose(0,0,0)),
//        GATE_WAIT_TAKE_3(new Pose(0,0,0)),
//
//        TO_SCORE_7(new Pose(0,0,0)),
//        SCORE_7(new Pose(0,0,0)),
//
//
//        PARKING(new Pose(0,0,0)),
//
//        TO_GATE_OPEN_4(new Pose(0,0,0)),
//        GATE_WAIT_4(new Pose(0,0,0)),
//        GATE_WAIT_TAKE_4(new Pose(0,0,0)),
//        GATE_TAKE_CURVA_4(new Pose(0,0,0)),
//        TO_SCORE_8(new Pose(0,0,0)),
//
//        SCORE_8(new Pose(0,0,0)),
//
//        TO_GATE_OPEN_5(new Pose(0,0,0)),
//        GATE_WAIT_5(new Pose(0,0,0)),
//        GATE_WAIT_TAKE_5(new Pose(0,0,0)),
//        GATE_TAKE_CURVA_5(new Pose(0,0,0)),
//        TO_SCORE_9(new Pose(0,0,0)),
//
//        SCORE_9(new Pose(0,0,0)),
//
//        ;
//
//        final Pose finalPose;
//        PathStates(Pose finalPose){
//            this.finalPose = finalPose;
//        }
//    }
//
//    public static double shootingTime = 530;
//
//    public static double turretBlue = -133;
//    public static double turretRed = 133;
//
//    public static double GATE_1_WAIT_OPEN = 300;
//    public static double GATE_2_WAIT_OPEN = 300;
//    public static double GATE_3_WAIT_OPEN = 450;
//
//    public static double GATE_1_WAIT_TAKE = 1950;
//    public static double GATE_2_WAIT_TAKE = 2000;
//    public static double GATE_3_WAIT_TAKE = 2000;
//
//    private Follower follower;
//    private boolean isBlue = false;
//    private boolean turretThird = false;
//    private boolean intakeOn = false;
//    private TurretControllerLLHeadTrack turretController;
//    private Niggantroller niggantroller;
//    private ElapsedTime actionTimer;
//    private ElapsedTime matchTimer ;
//
//    private PathChain START_TO_SCORE // 1 score
//            , SCORE1_TO_TAKE2, FINAL2_TO_SCORE2 // 1 taking from second line
//            , SCORE_2_TO_START3,GATE_TAKE // 2 taking from gate(1)
//            , GATE_TAKE_TO_START_0,GATE_TAKE_TO_CURVA
//            , SCORE_TO_TAKE1,TAKE1_TO_SCORE_4
//            , SCORE_4_TO_TAKE3,TAKE3_TO_SCORE_5
//            , TO_PARKING;
//
//
//    private void buildPaths(){
//        if(isBlue){
//
//
//            START_TO_SCORE = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Blue.Start.CLOSE_GATE_FACED,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.Start.CLOSE_GATE_FACED.getHeading(),FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading(),0.7)
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//
//            // =======================================TAKE1=========================================
//
//            /// ----------------------------------- TAKE 2 ------------------------------------------------
//            SCORE1_TO_TAKE2 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Blue.SCORE_POSE_GATE_FACED,FieldConstants.Blue.Take2.START_CURVE,FieldConstants.Blue.Take2.FINAL_CURVE))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.Take2.START.getHeading())
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//            FINAL2_TO_SCORE2 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Blue.Take2.FINAL_CURVE,FieldConstants.Blue.Take2.START_CURVE,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.Take2.START.getHeading())
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//
//            ///  ---------------------------------- GATE POD'EZD ------------------------------------------
//
//
//            SCORE_2_TO_START3 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Blue.SCORE_POSE_GATE_FACED,FieldConstants.Blue.Take2.START,FieldConstants.Blue.GATE_OPEN))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading())
//
//                    .build();
//
//
//            GATE_TAKE = follower.pathBuilder()
////                    .addPath(new BezierLine(FieldConstants.Blue.GATE_OPEN,FieldConstants.Blue.GATE_TAKE))
////                    .setLinearHeadingInterpolation(FieldConstants.Blue.GATE_OPEN.getHeading(),FieldConstants.Blue.GATE_TAKE.getHeading())
////                    .setTValueConstraint(0.995)
//
//                    .addPath(new BezierCurve(FieldConstants.Blue.GATE_OPEN,FieldConstants.Blue.GATE_TAKE_CURVE,FieldConstants.Blue.GATE_TAKE))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.GATE_OPEN.getHeading(),FieldConstants.Blue.GATE_TAKE.getHeading())
//
//                    .build();
//
//            GATE_TAKE_TO_CURVA = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Blue.GATE_TAKE,FieldConstants.Blue.GATE_TAKE_CURVA))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.GATE_TAKE.getHeading(),FieldConstants.Blue.GATE_TAKE_CURVA.getHeading())
//                    .setTValueConstraint(0.8)
//
//                    .build();
//
//            GATE_TAKE_TO_START_0 = follower.pathBuilder()
//
//                    .addPath(new BezierCurve(FieldConstants.Blue.GATE_TAKE_CURVA,FieldConstants.Blue.Take2.START,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.Take2.START.getHeading())
//
//                    .build();
//
//            ///  --------------------------------------TAKE 1 N SCORE --------------------------------------------
//
//            SCORE_TO_TAKE1 = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Blue.SCORE_POSE_GATE_FACED,FieldConstants.Blue.Take1.FINAL))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading(),FieldConstants.Blue.Take1.FINAL.getHeading())
//                    .setTValueConstraint(0.7)
//
//                    .build();
//
//            TAKE1_TO_SCORE_4 = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Blue.Take1.FINAL,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.Take1.FINAL.getHeading(),FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading())
//                    .build();
//
//            ///  ---------------------------------------TAKE 3 N SCORE ------------------------------------------
//
//            SCORE_4_TO_TAKE3 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Blue.SCORE_POSE_GATE_FACED,FieldConstants.Blue.Take3.START_CURVE,FieldConstants.Blue.Take3.FINAL_CURVE))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.Take2.START.getHeading())
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//            TAKE3_TO_SCORE_5 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Blue.Take3.FINAL_CURVE,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading())
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//            /// ----------------------------------PARKING----------------------------------------------------------
//
//            TO_PARKING = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Blue.SCORE_POSE_GATE_FACED,FieldConstants.Blue.Take2.START))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading(),FieldConstants.Blue.Take2.START.getHeading(),0.7)
//                    .setTValueConstraint(0.7)
//
//                    .build();
//
//
//        }else{
//
//            START_TO_SCORE = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Red.Start.CLOSE_GATE_FACED,FieldConstants.Red.SCORE_POSE_GATE_FACED))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.Start.CLOSE_GATE_FACED.getHeading(),FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading(),0.7)
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//
//            // =======================================TAKE1=========================================
//
//            /// ----------------------------------- TAKE 2 ------------------------------------------------
//            SCORE1_TO_TAKE2 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Red.SCORE_POSE_GATE_FACED,FieldConstants.Red.Take2.START_CURVE,FieldConstants.Red.Take2.FINAL_CURVE))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.Take2.START.getHeading())
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//            FINAL2_TO_SCORE2 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Red.Take2.FINAL_CURVE,FieldConstants.Red.Take2.START_CURVE,FieldConstants.Red.SCORE_POSE_GATE_FACED))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.Take2.START.getHeading())
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//
//            ///  ---------------------------------- GATE POD'EZD ------------------------------------------
//
//
//            SCORE_2_TO_START3 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Red.SCORE_POSE_GATE_FACED,FieldConstants.Red.Take2.START,FieldConstants.Red.GATE_OPEN))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading())
//
//                    .build();
//
//
//            GATE_TAKE = follower.pathBuilder()
////                    .addPath(new BezierLine(FieldConstants.Blue.GATE_OPEN,FieldConstants.Blue.GATE_TAKE))
////                    .setLinearHeadingInterpolation(FieldConstants.Blue.GATE_OPEN.getHeading(),FieldConstants.Blue.GATE_TAKE.getHeading())
////                    .setTValueConstraint(0.995)
//
//                    .addPath(new BezierCurve(FieldConstants.Red.GATE_OPEN,FieldConstants.Red.GATE_TAKE_CURVE,FieldConstants.Red.GATE_TAKE))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.GATE_OPEN.getHeading(),FieldConstants.Red.GATE_TAKE.getHeading())
//
//                    .build();
//
//
//            GATE_TAKE_TO_CURVA = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Red.GATE_TAKE,FieldConstants.Red.GATE_TAKE_CURVA))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.GATE_TAKE.getHeading(),FieldConstants.Red.GATE_TAKE_CURVA.getHeading())
//                    .setTValueConstraint(0.8)
//
//                    .build();
//
//            GATE_TAKE_TO_START_0 = follower.pathBuilder()
//
//                    .addPath(new BezierCurve(FieldConstants.Red.GATE_TAKE_CURVA,FieldConstants.Red.Take2.START,FieldConstants.Red.SCORE_POSE_GATE_FACED))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.Take2.START.getHeading())
//
//                    .build();
//
//            ///  --------------------------------------TAKE 1 N SCORE --------------------------------------------
//
//            SCORE_TO_TAKE1 = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Red.SCORE_POSE_GATE_FACED,FieldConstants.Red.Take1.FINAL))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading(),FieldConstants.Red.Take1.FINAL.getHeading())
//                    .setTValueConstraint(0.7)
//
//                    .build();
//
//            TAKE1_TO_SCORE_4 = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Red.Take1.FINAL,FieldConstants.Red.SCORE_POSE_GATE_FACED))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.Take1.FINAL.getHeading(),FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading())
//                    .build();
//
//            ///  ---------------------------------------TAKE 3 N SCORE ------------------------------------------
//
//            SCORE_4_TO_TAKE3 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Red.SCORE_POSE_GATE_FACED,FieldConstants.Red.Take3.START_CURVE,FieldConstants.Red.Take3.FINAL_CURVE))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.Take2.START.getHeading())
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//            TAKE3_TO_SCORE_5 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Red.Take3.FINAL_CURVE,FieldConstants.Red.SCORE_POSE_GATE_FACED))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading())
//                    .setTValueConstraint(0.995)
//
//                    .build();
//
//            /// ----------------------------------PARKING----------------------------------------------------------
//
//            TO_PARKING = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Red.SCORE_POSE_GATE_FACED,FieldConstants.Red.Take2.START))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading(),FieldConstants.Red.Take2.START.getHeading(),0.7)
//                    .setTValueConstraint(0.7)
//
//                    .build();
//
//        }
//
//    }
//
//
//    private void updatePaths(){
//        switch (pathState){
//            case START:
//                if(!follower.isBusy()){
//                    follower.followPath(START_TO_SCORE);
//                    turretRed = 133;
//                    turretBlue = -133;
//                    niggantroller.intakeEpt(-1);
//                    intakeOn = true;
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_1);
//                    matchTimer.reset();
//                }
//                break;
//            case TO_SCORE_1:
//                if(actionTimer.milliseconds()> 500){
//                    setPathState(PathStates.SCORE_1);
//                    niggantroller.shootBall(true);
//
//                }
//                break;
//            case SCORE_1:
//                if(actionTimer.milliseconds() > 700){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    turretRed = 133;
//                    turretBlue = -133;
//                    niggantroller.setShooterVelocity(amConfig.motorVelocityClose);
//                    niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoClose);
//                    setPathState(PathStates.START2_TO_FINAL2);
//                    follower.followPath(SCORE1_TO_TAKE2);
//                }
//                break;
//            case START2_TO_FINAL2:
//                if(!follower.isBusy()){
//                    setPathState(PathStates.TO_SCORE_2);
//                    follower.followPath(FINAL2_TO_SCORE2);
//                    niggantroller.toShootShooter(true);
//
//                }
//                break;
//
//            case TO_SCORE_2:
//                if(!follower.isBusy()){
//                    setPathState(PathStates.SCORE_2);
//                    niggantroller.shootBall(true);
//                }
//                break;
//
//            case SCORE_2:
//                if(actionTimer.milliseconds() > shootingTime){
//                    setPathState(PathStates.TO_GATE_OPEN_1);
//                    follower.followPath(SCORE_2_TO_START3);
////                    follower.setMaxPower(0.7);
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                }
//                break;
//
//
//
//            case TO_GATE_OPEN_1:
//                if(!follower.isBusy()){
//                    setPathState(PathStates.GATE_WAIT_1);
//                    follower.setMaxPower(1);
//                }
//                break;
//            case GATE_WAIT_1:
//                if(actionTimer.milliseconds() > GATE_1_WAIT_OPEN){
//                    follower.followPath(GATE_TAKE);
//                    setPathState(PathStates.GATE_WAIT_TAKE_1);
//                }
//                break;
//            case GATE_WAIT_TAKE_1:
//                if(actionTimer.milliseconds() > GATE_1_WAIT_TAKE){
//                    follower.followPath(GATE_TAKE_TO_CURVA);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.GATE_TAKE_CURVA);
//                }
//                break;
//
//            case GATE_TAKE_CURVA:
//                if(actionTimer.milliseconds() > 200){
//                    follower.followPath(GATE_TAKE_TO_START_0);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_3);
//                }
//                break;
//
//            case TO_SCORE_3:
//                if(!follower.isBusy()){
//                        niggantroller.shootBall(true);
//                        setPathState(PathStates.SCORE_3);
//                }
//                break;
//
//
//
//
//
//                ///  FIRST LINE ================================
//
//            case SCORE_3:
//                if(actionTimer.milliseconds() > shootingTime){
//                    setPathState(PathStates.TO_TAKE_4);
//                    follower.followPath(SCORE_TO_TAKE1);
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                }
//                break;
//
//            case TO_TAKE_4:
//                if(follower.getCurrentTValue()>0.92){
//                    follower.followPath(TAKE1_TO_SCORE_4);
//                    follower.setMaxPower(1);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_5);
//                }
//                break;
//            case TO_SCORE_5:
//                if(follower.getCurrentTValue() > 0.995){
//                    setPathState(PathStates.SCORE_5);
//                    niggantroller.shootBall(true);
//                }
//                break;
//            case SCORE_5:
//                if(actionTimer.milliseconds() > shootingTime){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    setPathState(PathStates.TO_GATE_OPEN_2);
//                    follower.followPath(SCORE_2_TO_START3);
////                    follower.setMaxPower(0.8);
//                }
//                break;
//
//
//                ///  GATE SECOND  ==============================
//
//            case TO_GATE_OPEN_2:
//                if(follower.getCurrentTValue() > 0.99){
//                    setPathState(PathStates.GATE_WAIT_2);
//                }
//                break;
//            case GATE_WAIT_2:
//                if(actionTimer.milliseconds() > GATE_2_WAIT_OPEN){
//                    follower.followPath(GATE_TAKE);
//                    follower.setMaxPower(1);
//                    setPathState(PathStates.GATE_WAIT_TAKE_2);
//                }
//                break;
//            case GATE_WAIT_TAKE_2:
//                if(actionTimer.milliseconds() > GATE_1_WAIT_TAKE){
//                    follower.followPath(GATE_TAKE_TO_CURVA);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.GATE_TAKE_CURVA_2);
//                }
//                break;
//
//            case GATE_TAKE_CURVA_2:
//                if(actionTimer.milliseconds() > 200){
//                    follower.followPath(GATE_TAKE_TO_START_0);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_4);
//                }
//                break;
//            case TO_SCORE_4:
//                if(follower.getCurrentTValue() > 0.995){
//                    niggantroller.shootBall(true);
//                    setPathState(PathStates.SCORE_4);
//                }
//                break;
//            case SCORE_4:
//                if(actionTimer.milliseconds() > shootingTime){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    follower.followPath(SCORE_2_TO_START3);
//                    setPathState(PathStates.TO_GATE_OPEN_3);
//                }
//                break;
//
//                ///  -----------------------------------GATE THIRD ----------------------------------------------------
//
//
//            case TO_GATE_OPEN_3:
//                if(follower.getCurrentTValue() > 0.99){
//                    setPathState(PathStates.GATE_WAIT_3);
//                }
//                break;
//            case GATE_WAIT_3:
//                if(actionTimer.milliseconds() > GATE_3_WAIT_OPEN){
//                    follower.followPath(GATE_TAKE);
//                    follower.setMaxPower(1);
//                    setPathState(PathStates.GATE_WAIT_TAKE_3);
//                }
//                break;
//            case GATE_WAIT_TAKE_3:
//                if(actionTimer.milliseconds() > GATE_1_WAIT_TAKE){
//                    follower.followPath(GATE_TAKE_TO_CURVA);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.GATE_TAKE_CURVA_3);
//                }
//                break;
//
//            case GATE_TAKE_CURVA_3:
//                if(actionTimer.milliseconds() > 200){
//                    follower.followPath(GATE_TAKE_TO_START_0);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_7);
//                }
//                break;
//            case TO_SCORE_7:
//                if(follower.getCurrentTValue() > 0.995){
//                    niggantroller.shootBall(true);
//                    setPathState(PathStates.SCORE_7);
//                }
//                break;
//            case SCORE_7:
//                if(actionTimer.milliseconds() > shootingTime){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    follower.followPath(SCORE_2_TO_START3);
//                    setPathState(PathStates.TO_GATE_OPEN_4);
//                }
//                break;
//
//                ///  GATE FOURTH =============================================================================
//
//            case TO_GATE_OPEN_4:
//                if(follower.getCurrentTValue() > 0.99){
//                    setPathState(PathStates.GATE_WAIT_4);
//                }
//                break;
//            case GATE_WAIT_4:
//                if(actionTimer.milliseconds() > GATE_3_WAIT_OPEN){
//                    follower.followPath(GATE_TAKE);
//                    follower.setMaxPower(1);
//                    setPathState(PathStates.GATE_WAIT_TAKE_4);
//                }
//                break;
//            case GATE_WAIT_TAKE_4:
//                if(actionTimer.milliseconds() > GATE_1_WAIT_TAKE){
//                    follower.followPath(GATE_TAKE_TO_CURVA);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.GATE_TAKE_CURVA_4);
//                }
//                break;
//
//            case GATE_TAKE_CURVA_4:
//                if(actionTimer.milliseconds() > 200){
//                    follower.followPath(GATE_TAKE_TO_START_0);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_8);
//                }
//                break;
//            case TO_SCORE_8:
//                if(follower.getCurrentTValue() > 0.995){
//                    niggantroller.shootBall(true);
//                    setPathState(PathStates.SCORE_8);
//                }
//                break;
//            case SCORE_8:
//                if(actionTimer.milliseconds() > shootingTime){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.ROBOT_RELATIVE);
////                    turretController.setFieldAngleTarget(270);
//                    turretController.setRobotRelativeAngle(0);
//                    follower.followPath(SCORE_2_TO_START3);
//                    setPathState(PathStates.TO_GATE_OPEN_5);
//                }
//                break;
//
//
//                ///  GATE FIFTH =====================================================================
//
//            case TO_GATE_OPEN_5:
//                if(follower.getCurrentTValue() > 0.99){
//                    setPathState(PathStates.GATE_WAIT_5);
//                }
//                break;
//            case GATE_WAIT_5:
//                if(actionTimer.milliseconds() > GATE_3_WAIT_OPEN){
//                    follower.followPath(GATE_TAKE);
//                    follower.setMaxPower(1);
//                    setPathState(PathStates.GATE_WAIT_TAKE_5);
//                }
//                break;
//            case GATE_WAIT_TAKE_5:
//                if(actionTimer.milliseconds() > GATE_1_WAIT_TAKE){
//                    follower.followPath(GATE_TAKE_TO_CURVA);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.GATE_TAKE_CURVA_5);
//                }
//                break;
//
//            case GATE_TAKE_CURVA_5:
//                if(actionTimer.milliseconds() > 200){
//                    follower.followPath(GATE_TAKE_TO_START_0);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_9);
//                }
//                break;
//            case TO_SCORE_9:
//                if(follower.getCurrentTValue() > 0.995){
//                    niggantroller.shootBall(true);
//                    setPathState(PathStates.SCORE_9);
//                }
//                break;
//            case SCORE_9:
//                if(actionTimer.milliseconds() > shootingTime){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.ROBOT_RELATIVE);
////                    turretController.setFieldAngleTarget(270);
//                    turretController.setRobotRelativeAngle(180);
//                    follower.followPath(TO_PARKING);
//                    setPathState(PathStates.PARKING);
//                }
//                break;
//
//
//        }
//    }
//
//    public void init(){
//
//        isBlue = amConfig.isBlue;
//
//
//
//
//        turretController = new TurretControllerLLHeadTrack();
//        turretController.initialize(hardwareMap,"turret");
//        turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.FIELD_ANGLE);
//        turretController.enableLimelightCorrection(false);
//
//        niggantroller = new Niggantroller(hardwareMap,telemetry);
//
//        follower = Constants.createFollower(hardwareMap);
//        if(isBlue){
//            niggantroller.setShooterVelocity(amConfig.motorVelocityClose);
//            follower.setStartingPose(FieldConstants.Blue.Start.CLOSE_GATE_FACED);
//            follower.setPose(FieldConstants.Blue.Start.CLOSE_GATE_FACED);
//            turretController.setTargetPoint(FieldConstants.Blue.GOAL_POSE.getX(),FieldConstants.Blue.GOAL_POSE.getY());
//            turretController.setFieldAngleTarget(turretBlue);
//        }else{
//            niggantroller.setShooterVelocity(amConfig.motorVelocityClose);
//            follower.setStartingPose(FieldConstants.Red.Start.CLOSE_GATE_FACED);
//            follower.setPose(FieldConstants.Red.Start.CLOSE_GATE_FACED);
//            turretController.setTargetPoint(FieldConstants.Red.GOAL_POSE.getX(),FieldConstants.Red.GOAL_POSE.getY());
//            turretController.setFieldAngleTarget(-225);
//        }
//        follower.update();
//
//        actionTimer = new ElapsedTime();
//        matchTimer = new ElapsedTime();
//        matchTimer.reset();
//        actionTimer.reset();
//        setPathState(PathStates.START);
//
//        niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoClose);
//
//        buildPaths();
//
//    }
//
//    PathStates pathState = PathStates.START;
//    private void setPathState(PathStates state){
//        pathState = state;
//        actionTimer.reset();
//    }
//
//    public void init_loop(){
//        telemetry.addData("isBlue",isBlue);
//        telemetry.addData("heading: ",follower.getPose().getHeading());
//        telemetry.addData("x: ",follower.getPose().getX());
//        telemetry.addData("y: ",follower.getPose().getY());
////        telemetry.addData("robotPose: ",)
//        telemetry.update();
//
//        follower.update();
//    }
//
//
//
//    public void loop(){
//        updatePaths();
//
////        if(matchTimer.milliseconds() > 29000){
////            Pose pose = follower.getPose().getCoordinateSystem().convertFromPedro(follower.getPose());
////        }
//
////        if(matchTimer.milliseconds() > 30500){
////            turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.ROBOT_RELATIVE);
//////                    turretController.setFieldAngleTarget(270);
////            turretController.setRobotRelativeAngle(0);
////
////        }
//        if(matchTimer.milliseconds() > 31000){
//            follower.breakFollowing();
//            follower.deactivateAllPIDFs();
//            follower.pausePathFollowing();
//            if(intakeOn){
//                niggantroller.intakeEpt(-1);
//                intakeOn = false;
//            }
//
//            niggantroller.toShootShooter(true);
//            niggantroller.shootBall(true);
//
//        }
//
//        hzOp.robotPose = follower.getPose();
//        hzOp.isAutos = true;
//
//        if(isBlue){
//            turretController.setTargetAngle(turretBlue);
//        }else{
//            turretController.setTargetAngle(turretRed);
//        }
//
//
//
//
//
//
//        follower.update();
////        switch (pathState){
////            case TO_SCORE_1:
////
////        }
//
//
//
////        if(pathState == PathStates.TO_SCORE_1 || pathState == PathStates.START){
////            turretController.update(follower.getPose());
////        }else{
//
////        }
//
//        if(turretThird){
////            if(!isBlue){
////                turretController.update(new Pose(follower.getPose().getX(),follower.getPose().getY(),0.76));
////            }else{
////                turretController.update(new Pose(follower.getPose().getX(),follower.getPose().getY(),-0.76));
////            }
//            turretController.update(follower.getPose());
//        }else{
//            turretController.update(follower.getCurrentPath().getLastControlPoint().getPose());
//        }
//
//
//        niggantroller.update(false);
//        turretController.showTelemetry(telemetry);
//        telemetry.addData("target angle: ",turretController.getTargetAngle());
//        telemetry.addData("x: ",follower.getPose().getX());
//        telemetry.addData("y: ",follower.getPose().getY());
//        telemetry.addData("heading: ",follower.getPose().getHeading());
//        telemetry.addData("state: ",pathState);
//        telemetry.addData("time: ",matchTimer.seconds());
//        telemetry.update();
//
//    }
//
//}
