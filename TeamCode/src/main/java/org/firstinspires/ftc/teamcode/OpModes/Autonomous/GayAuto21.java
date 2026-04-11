package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Controllers.Niggantroller;
import org.firstinspires.ftc.teamcode.Controllers.TurretControllers.AsmitBackup;
import org.firstinspires.ftc.teamcode.OpModes.TeleOp.testOp;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.AutoAction;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.Lambda;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.MoveUntilTValue;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.MoveUntilTime;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.MoveWithTriggersAndFinish;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.WaitAction;
import org.firstinspires.ftc.teamcode.Utils.Components.asmConfig;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.LinkedList;
import java.util.Queue;

@Autonomous(name = "FarAuto18+3", group = "1")
public class GayAuto21 extends OpMode {
    private Follower follower;
    private Queue<AutoAction> actions = new LinkedList<>();
    private AutoAction currentAction = null;
    private Niggantroller niggantroller=null;
    private AsmitBackup turretController = null;
    private ElapsedTime matchTimer = null;
    private boolean isBlue = false;

    private PathChain START_TO_SCORE, SCORE_TO_HUMAN, HUMAN_TO_SCORE,HUMAN_LEFT,HUMAN_RIGHT, SCORE_TO_TAKE_3, TAKE3_TO_SCORE,SCORE_TO_TAKE,TAKE_TO_SCORE;

    private double timeToShoot = 0.36;
    private double humanTimer = 0.5;
    private double transferSpeed = 0.85;
    private double timeBeforeShoot = 0.02;

    @Override
    public void start(){
        nextAction();
        matchTimer.reset();
//        niggantroller.intakePower(-1);
    }
    public void initRobot(){
        turretController = new AsmitBackup();
        turretController.initialize(hardwareMap,"leftTurret","rightTurret");
        turretController.setTurretMode(AsmitBackup.TurretMode.FIELD_TARGET);

        isBlue = asmConfig.isBlue;


        matchTimer =new ElapsedTime();
        matchTimer.reset();

        niggantroller = new Niggantroller(hardwareMap,telemetry);
        niggantroller.shootBall(false);
        follower = Constants.createFollower(hardwareMap);
        if(!isBlue){
            follower.setStartingPose(FieldConstants.Red.Long.START);
            turretController.setTargetPoint(asmConfig.targetGoalRedAutoFar.getX(),asmConfig.targetGoalRedAutoFar.getY());
        }else{
            follower.setStartingPose(FieldConstants.Blue.Long.START);
            turretController.setTargetPoint(asmConfig.targetGoalBlueAutoFar.getX(),asmConfig.targetGoalBlueAutoFar.getY());
        }
        turretController.update(follower.getPose());

        buildPaths();
    }
    @Override
    public void init() {
        initRobot();
        // =====================================QUEUE OF ACTIONS====================================
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);

        }));
        actions.add(new MoveUntilTime(follower, START_TO_SCORE,1,null));
        actions.add(new Lambda(()->{
            niggantroller.setStopper(false);
        }));
        actions.add(wait(timeBeforeShoot));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));

        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));

        actions.add(moveToTValue(SCORE_TO_TAKE_3,0.95));
        MoveWithTriggersAndFinish take3ToScore = new MoveWithTriggersAndFinish(follower,TAKE3_TO_SCORE,0.95);

        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        actions.add(take3ToScore);
        actions.add(new Lambda(()->niggantroller.setStopper(false)));
        actions.add(wait(timeBeforeShoot));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));

        // HUMAN====================================================================================
        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));
        actions.add(moveToTValue(SCORE_TO_HUMAN,0.95));
        actions.add(wait(0.3));
        actions.add(new MoveUntilTime(follower,HUMAN_LEFT,0.3,null));
        actions.add(new MoveUntilTime(follower,HUMAN_RIGHT,0.3,null));
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        MoveWithTriggersAndFinish humanToScore=  new MoveWithTriggersAndFinish(follower,HUMAN_TO_SCORE,0.95);

        actions.add(humanToScore);
        actions.add(new Lambda(()->niggantroller.setStopper(false)));
        actions.add(wait(timeBeforeShoot));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));
        // TAKE1====================================================================================
        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));
        actions.add(moveToTValue(SCORE_TO_TAKE,0.95));
        actions.add(wait(humanTimer));
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        actions.add(humanToScore);
        actions.add(new Lambda(()->niggantroller.setStopper(false)));
        actions.add(wait(0.5));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));
        // TAKE2====================================================================================
        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));
        actions.add(moveToTValue(SCORE_TO_TAKE,0.95));
        actions.add(wait(humanTimer));
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        actions.add(humanToScore);
        actions.add(new Lambda(()->niggantroller.setStopper(false)));
        actions.add(wait(0.5));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));
        // TAKE3====================================================================================
        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));
        actions.add(moveToTValue(SCORE_TO_TAKE,0.95));
        actions.add(wait(humanTimer));
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        actions.add(humanToScore);
        actions.add(new Lambda(()->niggantroller.setStopper(false)));
        actions.add(wait(0.5));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));
        // TAKE4====================================================================================
        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));
        actions.add(moveToTValue(SCORE_TO_TAKE,0.95));
        actions.add(wait(humanTimer));
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        actions.add(humanToScore);
        actions.add(new Lambda(()->niggantroller.setStopper(false)));
        actions.add(wait(0.5));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));
        // TAKE5====================================================================================
        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));
        actions.add(moveToTValue(SCORE_TO_TAKE,0.95));
        actions.add(wait(humanTimer));
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        actions.add(humanToScore);
        actions.add(new Lambda(()->niggantroller.setStopper(false)));
        actions.add(wait(0.5));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));
        // TAKE6====================================================================================
        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));
        actions.add(moveToTValue(SCORE_TO_TAKE,0.95));
        actions.add(wait(humanTimer));
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        actions.add(humanToScore);
        actions.add(new Lambda(()->niggantroller.setStopper(false)));
        actions.add(wait(0.5));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));
        // TAKE7====================================================================================
        actions.add(new Lambda(()->{
            niggantroller.shootBall(false);
            niggantroller.setStopper(true);
            niggantroller.toShootShooter(false);
            niggantroller.intakePower(-1);
        }));
        actions.add(moveToTValue(SCORE_TO_TAKE,0.95));
        actions.add(wait(humanTimer));
        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
            niggantroller.intakePower(0);
        }));
        actions.add(humanToScore);
        actions.add(new Lambda(()->{
            niggantroller.setStopper(false);
        }));
        actions.add(wait(0.5));
        actions.add(new Lambda(()->{
            niggantroller.shootBall(true,transferSpeed);
        }));
        actions.add(wait(timeToShoot));


        niggantroller.setShooterVelocity(asmConfig.motorVelocityLong);
        niggantroller.setDirectionPos(0.7);
    }




    private AutoAction moveToTValue(PathChain path,double Tvalue) {
        return new MoveUntilTValue(follower, path,Tvalue);
    }

    private AutoAction wait(double seconds) {
        return new WaitAction(seconds);
    }


    private void nextAction() {
        if (!actions.isEmpty()) {
            currentAction = actions.poll();
            currentAction.start();
        } else {
            currentAction = null;
        }
    }

    @Override
    public void init_loop(){
        follower.update();
        telemetry.addData("X: ",follower.getPose().getX());
        telemetry.addData("Y: ",follower.getPose().getY());
        telemetry.addData("isBlue: ",isBlue);
        telemetry.update();
    }

    @Override
    public void loop() {
        follower.update();
        niggantroller.update(false);





        if(matchTimer.milliseconds() > 31000){
            follower.breakFollowing();
            follower.deactivateAllPIDFs();
            niggantroller.intakePower(0);
            niggantroller.toShootShooter(false);
        }else{
            if (currentAction != null ) {
                currentAction.update();
                if (currentAction.isFinished()) {
                    currentAction.end();
                    nextAction();
                }
            }
        }

        turretController.setTurretMode(AsmitBackup.TurretMode.FIELD_TARGET);
        turretController.update(follower.getCurrentPath().getLastControlPoint().getPose());
        testOp.robotPose = new Pose(follower.getPose().getX()-2.5,follower.getPose().getY(),follower.getPose().getHeading());
        testOp.isAutos = true;

        turretController.setVelocities(follower.getVelocity().getXComponent(),follower.getVelocity().getYComponent(), follower.getAngularVelocity());

        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.addData("Tvalue",follower.getCurrentTValue());
//        telemetry.addData("Current RPM: ",niggantroller.getShooterSpeed());
        telemetry.addData("matchTimer: ", matchTimer.milliseconds());
        telemetry.update();
    }

    private void buildPaths() {
        if(!isBlue){
            HUMAN_LEFT = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Long.Human.HUMAN_FINAL,FieldConstants.Red.Long.Human.HUMAN_LEFT))
                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.Human.HUMAN_FINAL.getHeading(),FieldConstants.Red.Long.Human.HUMAN_LEFT.getHeading())
                    .build();

            HUMAN_RIGHT = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Long.Human.HUMAN_FINAL,FieldConstants.Red.Long.Human.HUMAN_RIGHT))
                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.Human.HUMAN_FINAL.getHeading(),FieldConstants.Red.Long.Human.HUMAN_RIGHT.getHeading())
                    .build();

            START_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Long.START,FieldConstants.Red.Long.SCORE_POSE))
                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.START.getHeading(),FieldConstants.Red.Long.SCORE_POSE.getHeading())
                    .build();

            SCORE_TO_HUMAN = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Long.SCORE_POSE,FieldConstants.Red.Long.Human.HUMAN_FINAL))
                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.SCORE_POSE.getHeading(),FieldConstants.Red.Long.Human.HUMAN_FINAL.getHeading())
                    .build();

            HUMAN_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Long.Human.HUMAN_FINAL,FieldConstants.Red.Long.SCORE_POSE))
                    .setLinearHeadingInterpolation(FieldConstants.Red.Long.Human.HUMAN_FINAL.getHeading(), FieldConstants.Red.Long.SCORE_POSE.getHeading())
                    .build();

            SCORE_TO_TAKE_3 = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Red.Long.SCORE_POSE,FieldConstants.Red.Long.Take3.FINAL_CURVE,FieldConstants.Red.Long.Take3.FINAL))
                    .setConstantHeadingInterpolation(FieldConstants.Red.Long.SCORE_POSE.getHeading())
                    .build();

            TAKE3_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Long.Take3.FINAL,FieldConstants.Red.Long.SCORE_POSE))
                    .setConstantHeadingInterpolation(FieldConstants.Red.Long.SCORE_POSE.getHeading())
                    .build();

            SCORE_TO_TAKE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Long.SCORE_POSE,FieldConstants.Red.Long.Take.FINAL))
                    .setConstantHeadingInterpolation(FieldConstants.Red.Long.Take.FINAL.getHeading())
                    .build();
            TAKE_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Long.Take.FINAL,FieldConstants.Red.Long.SCORE_POSE))
                    .setConstantHeadingInterpolation(FieldConstants.Red.Long.SCORE_POSE.getHeading())
                    .build();
        }else{
            HUMAN_LEFT = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Long.Human.HUMAN_FINAL,FieldConstants.Blue.Long.Human.HUMAN_LEFT))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.Human.HUMAN_FINAL.getHeading(),FieldConstants.Blue.Long.Human.HUMAN_LEFT.getHeading())
                    .build();

            HUMAN_RIGHT = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Long.Human.HUMAN_FINAL,FieldConstants.Blue.Long.Human.HUMAN_RIGHT))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.Human.HUMAN_FINAL.getHeading(),FieldConstants.Blue.Long.Human.HUMAN_RIGHT.getHeading())
                    .build();

            START_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Long.START,FieldConstants.Blue.Long.SCORE_POSE))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.START.getHeading(),FieldConstants.Blue.Long.SCORE_POSE.getHeading())
                    .build();

            SCORE_TO_HUMAN = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Long.SCORE_POSE,FieldConstants.Blue.Long.Human.HUMAN_FINAL))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.SCORE_POSE.getHeading(),FieldConstants.Blue.Long.Human.HUMAN_FINAL.getHeading())
                    .build();

            HUMAN_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Long.Human.HUMAN_FINAL,FieldConstants.Blue.Long.SCORE_POSE))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.Long.Human.HUMAN_FINAL.getHeading(), FieldConstants.Blue.Long.SCORE_POSE.getHeading())
                    .build();

            SCORE_TO_TAKE_3 = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Blue.Long.SCORE_POSE,FieldConstants.Blue.Long.Take3.FINAL_CURVE,FieldConstants.Blue.Long.Take3.FINAL))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.Long.SCORE_POSE.getHeading())
                    .build();

            TAKE3_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Long.Take3.FINAL,FieldConstants.Blue.Long.SCORE_POSE))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.Long.SCORE_POSE.getHeading())
                    .build();

            SCORE_TO_TAKE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Long.SCORE_POSE,FieldConstants.Blue.Long.Take.FINAL))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.Long.Take.FINAL.getHeading())
                    .build();
            TAKE_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Long.Take.FINAL,FieldConstants.Blue.Long.SCORE_POSE))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.Long.SCORE_POSE.getHeading())
                    .build();
        }



    }
}

/*
              ___
            /  |  \
           |   |   |
           |       |
           |       |
           |       |
           |       |
           |       |
           |       |
           |       |
           |       |
           |       |
          /        \
         /          \
        /     /\     \
        \____/  \____/

 */