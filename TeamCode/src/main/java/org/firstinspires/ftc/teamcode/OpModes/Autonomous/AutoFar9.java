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
//@Autonomous(name= "Far auto",group = "2")
//public class AutoFar9 extends OpMode {
//    private enum PathStates{
//        START(new Pose(0, 72, 0)),
//
//        SCORE_DRIVE(new Pose(0,0,0)),
//        SCORE_2_TO_GATE_START(new Pose(0,0,0)),
//        GATE_START_TO_OPEN(new Pose(0,0,0)),
//
//        TO_SCORE_1(new Pose(0,0,0)),
//        SCORE_1(new Pose(0,0,0)),
//
//        TO_TAKE_3(new Pose(0,0,0)),
//
//        TAKING_1(new Pose(0,0,0)),
//        TO_SCORE_2(new Pose(0,0,0)),
//        START2_TO_FINAL2(new Pose(0,0,0)),
//        SCORE_2(new Pose(0,0,0)),
//
//        TAKE_HUMAN(new Pose(0,0,0)),
//
//
//
//        TO_GATE_OPEN_1(new Pose(0,0,0)),
//        SCORE_2_TO_START3(new Pose(0,0,0)),
//        GATE_WAIT_1(new Pose(0,0,0)),
//        GATE_TAKE(new Pose(0,0,0)),
//        GATE_WAIT_TAKE_1(new Pose(0,0,0)),
//
//        FINAL2_TO_START2(new Pose(0,0,0)),
//
//        TO_SCORE_3(new Pose(0,0,0)),
//        SCORE_3(new Pose(0,0,0)),
//
//        GATE_TAKE_TO_START_0(new Pose(0,0,0)),
//        SCORE_3_TO_START4(new Pose(0,0,0)),
//        TO_GATE_OPEN_2(new Pose(0,0,0)),
//        GATE_WAIT_TAKE_2(new Pose(0,0,0)),
//        GATE_TAKE_2_TO_START_0(new Pose(0,0,0)),
//
//        TAKE_3_TO_SCORE(new Pose(0,0,0)),
//        TO_GATE(new Pose(0,0,0)),
//        TO_TAKING_3(new Pose(0,0,0)),
//        TAKING_3(new Pose(0,0,0)),
//        TO_SCORE_4(new Pose(0,0,0)),
//        SCORE_4(new Pose(0,0,0)),
//
//        TO_TAKE_4(new Pose(0,0,0)),
//
//        TO_GATE_1(new Pose(0,0,0)),
//        GATE_WAIT(new Pose(0,0,0)),
//        GATE_TO_GATE_1(new Pose(0,0,0)),
//        GATE(new Pose(0,0,0)),
//        GATE_WAIT_2(new Pose(0,0,0)),
//
//        TO_SCORE_5(new Pose(0,0,0)),
//        SCORE_5(new Pose(0,0,0)),
//
//
//        TO_GATE_2(new Pose(0,0,0)),
//        GATE_WAIT2(new Pose(0,0,0)),
//        GATE_TO_GATE_2(new Pose(0,0,0)),
//        GATE2(new Pose(0,0,0)),
//        GATE_WAIT_3(new Pose(0,0,0)),
//
//        TO_SCORE_6(new Pose(0,0,0)),
//        SCORE_6(new Pose(0,0,0)),
//
//
//        PARKING(new Pose(0,0,0)),
//
//        ;
//
//        final Pose finalPose;
//        PathStates(Pose finalPose){
//            this.finalPose = finalPose;
//        }
//    }
//
//    public static double shootingTime = 750;
//
//    private Follower follower;
//    private boolean isBlue = false;
//    private TurretControllerLLHeadTrack turretController;
//    private Niggantroller niggantroller;
//    private ElapsedTime actionTimer;
//    private ElapsedTime matchTimer ;
//
//    private PathChain START_TO_SCORE
//        ,SCORE_1_TO_TAKE_3,TAKE_3_TO_SCORE
//        ,SCORE_2_TO_TAKE_HUMAN,HUMAN_TO_SCORE,PARKING
//
//    ;
//
//
//    private void buildPaths(){
//        if(isBlue){
//            START_TO_SCORE = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Blue.Long.START_POSE,FieldConstants.Blue.Long.SCORE_POSE))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.START_POSE.getHeading(),FieldConstants.Blue.Long.SCORE_POSE.getHeading())
//
//                    .build();
//
//
//            ///  SCORE 1===========================================================================
//            SCORE_1_TO_TAKE_3 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Blue.Long.SCORE_POSE,FieldConstants.Blue.Long.Take3.START_CURVE,FieldConstants.Blue.Long.Take3.FINAL_CURVE))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.SCORE_POSE.getHeading(),FieldConstants.Blue.Long.Take3.FINAL_CURVE.getHeading())
//
//                    .build();
//
//            TAKE_3_TO_SCORE = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Blue.Long.Take3.FINAL_CURVE,FieldConstants.Blue.Long.Take3.START_CURVE,FieldConstants.Blue.Long.SCORE_POSE))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.Take3.FINAL_CURVE.getHeading(),FieldConstants.Blue.Long.SCORE_POSE.getHeading())
//
//                    .build();
//
//            ///  HUMAN TO SCORE ===================================================================
//
//            SCORE_2_TO_TAKE_HUMAN = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Blue.Long.SCORE_POSE,FieldConstants.Blue.Long.TakeHuman.FINAL))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.Long.TakeHuman.START.getHeading())
//                    .setTValueConstraint(0.8)
//
//                    .addPath(new BezierLine(FieldConstants.Blue.Long.TakeHuman.FINAL,FieldConstants.Blue.Long.TakeHuman.START))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.Long.TakeHuman.START.getHeading())
//                    .setTValueConstraint(0.7)
//
//                    .addPath(new BezierCurve(FieldConstants.Blue.Long.TakeHuman.START,FieldConstants.Blue.Long.TakeHuman.FINAL))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.Long.TakeHuman.START.getHeading())
//                    .setTValueConstraint(0.85)
//
//                    .build();
//
//            HUMAN_TO_SCORE = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Blue.Long.TakeHuman.FINAL,FieldConstants.Blue.Long.SCORE_POSE))
//                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.TakeHuman.FINAL.getHeading(),FieldConstants.Blue.Long.SCORE_POSE.getHeading())
//
//                    .build();
//
//            PARKING = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Blue.Long.SCORE_POSE,FieldConstants.Blue.Long.TakeHuman.START))
//                    .setConstantHeadingInterpolation(FieldConstants.Blue.Long.Take3.START_CURVE.getHeading())
//
//                    .build();
//
//        }else{
//            START_TO_SCORE = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Red.Long.START_POSE,FieldConstants.Red.Long.SCORE_POSE))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.START_POSE.getHeading(),FieldConstants.Red.Long.SCORE_POSE.getHeading())
//
//                    .build();
//
//
//            ///  SCORE 1===========================================================================
//            SCORE_1_TO_TAKE_3 = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Red.Long.SCORE_POSE,FieldConstants.Red.Long.Take3.START_CURVE,FieldConstants.Red.Long.Take3.FINAL_CURVE))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.SCORE_POSE.getHeading(),FieldConstants.Red.Long.Take3.FINAL_CURVE.getHeading())
//
//                    .build();
//
//            TAKE_3_TO_SCORE = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Red.Long.Take3.FINAL_CURVE,FieldConstants.Red.Long.Take3.START_CURVE,FieldConstants.Red.Long.SCORE_POSE))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.Take3.FINAL_CURVE.getHeading(),FieldConstants.Red.Long.SCORE_POSE.getHeading())
//
//                    .build();
//
//            ///  HUMAN TO SCORE ===================================================================
//
//            SCORE_2_TO_TAKE_HUMAN = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Red.Long.SCORE_POSE,FieldConstants.Red.Long.TakeHuman.FINAL))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.Long.TakeHuman.START.getHeading())
//                    .setTValueConstraint(0.8)
//
//                    .addPath(new BezierLine(FieldConstants.Red.Long.TakeHuman.FINAL,FieldConstants.Red.Long.TakeHuman.START))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.Long.TakeHuman.START.getHeading())
//                    .setTValueConstraint(0.7)
//
//                    .addPath(new BezierCurve(FieldConstants.Red.Long.TakeHuman.START,FieldConstants.Red.Long.TakeHuman.FINAL))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.Long.TakeHuman.START.getHeading())
//                    .setTValueConstraint(0.85)
//
//                    .build();
//
//            HUMAN_TO_SCORE = follower.pathBuilder()
//                    .addPath(new BezierCurve(FieldConstants.Red.Long.TakeHuman.FINAL,FieldConstants.Red.Long.SCORE_POSE))
//                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.TakeHuman.FINAL.getHeading(),FieldConstants.Red.Long.SCORE_POSE.getHeading())
//
//                    .build();
//
//            PARKING = follower.pathBuilder()
//                    .addPath(new BezierLine(FieldConstants.Red.Long.SCORE_POSE,FieldConstants.Red.Long.TakeHuman.START))
//                    .setConstantHeadingInterpolation(FieldConstants.Red.Long.Take3.START_CURVE.getHeading())
//
//                    .build();
//
//        }
//
//    }
//
//
//    private void updatePaths(){
//
//
//
//        switch (pathState){
//            case START:
//                if(!follower.isBusy()){
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_1);
//                    follower.followPath(START_TO_SCORE);
//                    niggantroller.intakeEpt(-1);
//                    if(isBlue){
//                        turretController.setTargetPoint(FieldConstants.Blue.Long.GOAL_POSE.getX(),FieldConstants.Blue.Long.GOAL_POSE.getY());
//                    }
//                    else{
//                        turretController.setTargetPoint(FieldConstants.Red.Long.GOAL_POSE.getX(),FieldConstants.Red.Long.GOAL_POSE.getY());
//                    }
//
//                    turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.FIELD_TARGET);
//                }
//                break;
//            case TO_SCORE_1:
//                if(!follower.isBusy() && actionTimer.milliseconds() > 1500){
//                    setPathState(PathStates.SCORE_1);
//                    niggantroller.shootBall(true);
//                }
//                break;
//            case SCORE_1:
//                if(!follower.isBusy() && actionTimer.milliseconds() > shootingTime){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    setPathState(PathStates.TO_TAKE_3);
//                    follower.followPath(SCORE_1_TO_TAKE_3);
//                }
//                break;
//            case TO_TAKE_3:
//                if(!follower.isBusy()){
//                    follower.followPath(TAKE_3_TO_SCORE);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_2);
//                }
//                break;
//            case TO_SCORE_2:
//                if(!follower.isBusy() & actionTimer.milliseconds() > 1500){
//                    niggantroller.shootBall(true);
//                    setPathState(PathStates.SCORE_2);
//                }
//                break;
//            case SCORE_2:
//                if(!follower.isBusy() && actionTimer.milliseconds() > shootingTime){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    setPathState(PathStates.TAKE_HUMAN);
//                    follower.followPath(SCORE_2_TO_TAKE_HUMAN);
//                }
//                break;
//            case TAKE_HUMAN:
//                if(!follower.isBusy()){
//                    follower.followPath(HUMAN_TO_SCORE);
//                    niggantroller.toShootShooter(true);
//                    setPathState(PathStates.TO_SCORE_3);
//                }
//                break;
//            case TO_SCORE_3:
//                if(!follower.isBusy() & actionTimer.milliseconds() > 1500){
//                    niggantroller.shootBall(true);
//                    setPathState(PathStates.SCORE_3);
//                }
//                break;
//            case SCORE_3:
//                if(!follower.isBusy() && actionTimer.milliseconds() > shootingTime){
//                    niggantroller.shootBall(false);
//                    niggantroller.toShootShooter(false);
//                    niggantroller.intakeEpt(-1);
//                    setPathState(PathStates.PARKING);
//                    follower.followPath(PARKING);
//
//                }
//                break;
//        }
//    }
//
//
//    // SHLYUHAROBOT
//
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
//        turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.FIELD_TARGET);
//        turretController.enableLimelightCorrection(false);
//
//        niggantroller = new Niggantroller(hardwareMap,telemetry);
//
//        follower = Constants.createFollower(hardwareMap);
//        if(isBlue){
//            niggantroller.setShooterVelocity(amConfig.motorVelocityLong);
//            follower.setStartingPose(FieldConstants.Blue.Long.START_POSE);
//            follower.setPose(FieldConstants.Blue.Long.START_POSE);
//            niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoLong);
////            turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.ROBOT_RELATIVE);
////                    turretController.setFieldAngleTarget(270);
////            turretController.setRobotRelativeAngle(0);
////            turretController.setFieldAngleTarget(asmConfig.targetTurretLongFieldCentricBlue -5);
//            turretController.setTargetPoint(FieldConstants.Blue.Long.GOAL_POSE.getX(),FieldConstants.Blue.Long.GOAL_POSE.getY());
//        }else{
//            niggantroller.setShooterVelocity(amConfig.motorVelocityLong);
//            follower.setStartingPose(FieldConstants.Red.Long.START_POSE);
//            niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoLong);
//            follower.setPose(FieldConstants.Red.Long.START_POSE);
////            turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.ROBOT_RELATIVE);
////                    turretController.setFieldAngleTarget(270);
////            turretController.setRobotRelativeAngle(0);
//            turretController.setTargetPoint(FieldConstants.Red.Long.GOAL_POSE.getX(),FieldConstants.Red.Long.GOAL_POSE.getY());
//        }
//        follower.update();
//
//        actionTimer = new ElapsedTime();
//        matchTimer = new ElapsedTime();
//        matchTimer.reset();
//        actionTimer.reset();
//        setPathState(PathStates.START);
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
//        telemetry.update();
//
//        follower.update();
//    }
//
//
//
//    public void loop(){
//        updatePaths();
//        niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoLong);
//
//        if(matchTimer.milliseconds() > 29500){
//            turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.ROBOT_RELATIVE);
////                    turretController.setFieldAngleTarget(270);
//            turretController.setRobotRelativeAngle(0);
//        }
//        if(matchTimer.milliseconds() > 30500){
//            requestOpModeStop();
//        }
//
//        hzOp.robotPose = follower.getPose();
////        hzOp.isAutos = true;
//
//
//        follower.update();
//
//        niggantroller.update(false);
//        turretController.update(follower.getPose());
//        turretController.showTelemetry(telemetry);
//        telemetry.addData("x: ",follower.getPose().getX());
//        telemetry.addData("y: ",follower.getPose().getY());
//        telemetry.addData("heading: ",follower.getPose().getHeading());
//        telemetry.addData("state: ",pathState);
//        telemetry.update();
//
//    }
//
//}
