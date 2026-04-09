package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Controllers.Niggantroller;
import org.firstinspires.ftc.teamcode.Controllers.TurretControllers.AsmitSuri;
import org.firstinspires.ftc.teamcode.Controllers.TurretControllers.AsmitSuriPisya;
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

@Autonomous(name = "21Auto", group = "1")
public class Auto21 extends OpMode {
    private Follower follower;
    private Queue<AutoAction> actions = new LinkedList<>();
    private AutoAction currentAction = null;
    private Niggantroller niggantroller=null;
    private AsmitSuriPisya turretController = null;
    private ElapsedTime mathctimer = null;
    private boolean isBlue = false;

    private PathChain START_TO_TAKE2,TAKE2_TO_SCORE,SCORE_TO_GATE,GATE_TAKE,GATE_OPEN,GATE_TO_SCORE,GATE_TO_SCORE_LEAVE,SCORE_TO_TAKE1,TAKE1_TO_SCORE, SCORE_TO_TAKE3, TAKE3_TO_SCORE,TAKE3_TO_AFTERAUTO;

    private double timeToShoot = 0.3;

    @Override
    public void start(){
        nextAction();
        mathctimer.reset();
        niggantroller.intakeEpt(-1);
    }

    @Override
    public void init() {
        turretController = new AsmitSuriPisya();
        turretController.initialize(hardwareMap,"leftTurret","rightTurret");
        turretController.setTurretMode(AsmitSuriPisya.TurretMode.FIELD_TARGET);

        isBlue = asmConfig.isBlue;

        if(!isBlue){
            turretController.setFieldAngleTarget(35);
            turretController.setTargetPoint(asmConfig.targetGoalRedAuto.getX(),asmConfig.targetGoalRedAuto.getY());
        }else{
            turretController.setFieldAngleTarget(-35);
            turretController.setTargetPoint(asmConfig.targetGoalBlueAuto.getX(),asmConfig.targetGoalBlueAuto.getY());
        }


        mathctimer =new ElapsedTime();
        mathctimer.reset();

        niggantroller = new Niggantroller(hardwareMap,telemetry);
        niggantroller.shootBall(false);
//        isBlue = amConfig.isBlue;
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(FieldConstants.Red.Start.CLOSE_GATE_FACED);
//        follower.setPose(new Pose(0, 0, 0));
        follower.setMaxPower(1);
        turretController.update(follower.getPose());

        buildPaths();


        // ======================================ACTIONS============================================
        MoveWithTriggersAndFinish startToScore = new MoveWithTriggersAndFinish(follower,START_TO_TAKE2,0.95);
        startToScore.addTrigger(0.04,
                () ->niggantroller.shootBall(true));
        startToScore.addTrigger(0.4,()->
        {
            niggantroller.shootBall(false);
            turretController.setFieldAngleTarget(asmConfig.targetTurretCloseFieldCentricAuto);
            niggantroller.setShooterVelocity(1200);
            niggantroller.setDirectionPos(0.5);
//            niggantroller.intakeEpt(-1);
//            niggantroller.toShootShooter(false);
        });



        // =====================================QUEUE OF ACTIONS====================================

        actions.add(new Lambda(()->{
            niggantroller.toShootShooter(true);
//            niggantroller.intakeEpt(-1); // on
            niggantroller.shootBall(false);
//            sleep(1000);

        }));
        actions.add(startToScore);
        actions.add(new Lambda(
                ()->{
                    niggantroller.toShootShooter(true);
//                    niggantroller.intakeEpt(-1); //off
                }
        ));
        actions.add(moveToTValue(TAKE2_TO_SCORE,0.95));
//        actions.add(wait(0.05));
        actions.add(new Lambda(()->{
            niggantroller.intakeEpt(0);
            niggantroller.setStopper(false);
        }));
        actions.add(wait(0.05));
        actions.add(new Lambda(
                ()->{
//                    follower.holdPoint(FieldConstants.Red.SCORE_POSE_GATE_FACED);
                    niggantroller.shootBall(true);
//                    niggantroller.intakeEpt(-1);//on

                }
        ));

        actions.add(wait(timeToShoot));
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(false);
                    niggantroller.intakeEpt(0);
                    niggantroller.toShootShooter(false);
                }
        ));
        actions.add(new Lambda(
                ()->{
                    niggantroller.intakeEpt(-1);
                }
        ));
        actions.add(moveToTValue(SCORE_TO_GATE,0.95));
        actions.add(wait(0.2));

        actions.add(new MoveUntilTime(follower, GATE_OPEN,1.3,null));
        actions.add(new MoveUntilTime(follower,GATE_TAKE,0.45,null));
        actions.add(new Lambda(
                ()->{
                    niggantroller.toShootShooter(true);
                }
        ));

        MoveWithTriggersAndFinish gateToScore = new MoveWithTriggersAndFinish(follower,GATE_TO_SCORE,0.95);
        gateToScore.addTrigger(0.2,()->niggantroller.intakeEpt(0));

        actions.add(gateToScore);
//        actions.add(wait(0.05));
        actions.add(new Lambda(()->{
            niggantroller.intakeEpt(0);
            niggantroller.setStopper(false);
        }));
        actions.add(wait(0.05));
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(true);

                }
        ));
        actions.add(wait(timeToShoot));
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(false);
                    niggantroller.toShootShooter(false);
                }
        ));

        //TAKE1
        actions.add(moveToTValue(SCORE_TO_TAKE1,0.95));
        actions.add(new Lambda(
                ()->{
                    niggantroller.toShootShooter(true);
                    niggantroller.intakeEpt(0);
                }
        ));
        actions.add(moveToTValue(TAKE1_TO_SCORE,0.95));
//        actions.add(wait(0.05));
        actions.add(new Lambda(()->{
            niggantroller.intakeEpt(0);
            niggantroller.setStopper(false);
        }));
        actions.add(wait(0.05));
        actions.add(new Lambda(
                ()->{

                    niggantroller.shootBall(true);
                }
        ));
        actions.add(wait(timeToShoot));

        //GATE PIUPIU 2
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(false);
                    niggantroller.intakeEpt(0);
                    niggantroller.toShootShooter(false);
                }
        ));
        actions.add(new Lambda(
                ()->{
                    niggantroller.intakeEpt(-1);
                }
        ));
        actions.add(moveToTValue(SCORE_TO_GATE,0.95));
        actions.add(wait(0.2));

        actions.add(new MoveUntilTime(follower, GATE_OPEN,1.1,null));
        actions.add(new MoveUntilTime(follower,GATE_TAKE,0.35,null));
        actions.add(new Lambda(
                ()->{
                    niggantroller.toShootShooter(true);

                }
        ));

        MoveWithTriggersAndFinish gateToScore2 = new MoveWithTriggersAndFinish(follower,GATE_TO_SCORE,0.95);
        gateToScore.addTrigger(0.2,()->niggantroller.intakeEpt(0));

        actions.add(gateToScore2);
        actions.add(new Lambda(()->{
            niggantroller.intakeEpt(0);
            niggantroller.setStopper(false);
        }));
        actions.add(wait(0.05));
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(true);

                }
        ));
        actions.add(wait(timeToShoot));



        // GATE PIUPIU 3
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(false);
                    niggantroller.toShootShooter(false);
                    niggantroller.intakeEpt(0);

                }
        ));
        actions.add(new Lambda(
                ()->{
                    niggantroller.intakeEpt(-1);
                }
        ));
        actions.add(moveToTValue(SCORE_TO_GATE,0.95));
        actions.add(wait(0.2));

        actions.add(new MoveUntilTime(follower, GATE_OPEN,1.6,null));
        actions.add(wait(0.35));
        actions.add(new MoveUntilTime(follower,GATE_TAKE,0.6,null));
        actions.add(new Lambda(
                ()->{
                    niggantroller.toShootShooter(true);
                }
        ));
//ramazan gay i dura
        MoveWithTriggersAndFinish gateToScore3 = new MoveWithTriggersAndFinish(follower,GATE_TO_SCORE,0.95);
        gateToScore.addTrigger(0.2,()->niggantroller.intakeEpt(0));

        actions.add(gateToScore3);
//        actions.add(wait(0.05));
        actions.add(new Lambda(()->{
            niggantroller.intakeEpt(0);
            niggantroller.setStopper(false);
        }));
        actions.add(wait(0.05));
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(true);

                }
        ));
        actions.add(wait(timeToShoot));


        //TAKE 3
        actions.add(new Lambda(
                ()->{
                    niggantroller.toShootShooter(false);
                    niggantroller.shootBall(false);
                }
        ));

        actions.add(moveToTValue(SCORE_TO_TAKE3,0.95));
        actions.add(new Lambda(
                ()->{
                    niggantroller.toShootShooter(true);
                    niggantroller.intakeEpt(0);

                }
        ));
        actions.add(moveToTValue(TAKE3_TO_SCORE,0.95));
//        actions.add(wait(0.05));
        actions.add(new Lambda(()->{
            niggantroller.intakeEpt(0);
            niggantroller.setStopper(false);
        }));
        actions.add(wait(0.05));
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(true);
                }
        ));
        actions.add(wait(timeToShoot));
        actions.add(new Lambda(
                ()->{
                    niggantroller.shootBall(false);
                }
        ));
        actions.add(moveToTValue(TAKE3_TO_AFTERAUTO,0.95));


        niggantroller.setShooterVelocity(asmConfig.motorVelocityClose);
        niggantroller.setDirectionPos(0.5);


        telemetry.addData("isBlue: ",isBlue);
          telemetry.update();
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
        telemetry.update();
    }

    @Override
    public void loop() {
        follower.update();
        niggantroller.update(false);



        if (currentAction != null) {
            currentAction.update();
            if (currentAction.isFinished()) {
                currentAction.end();
                nextAction();
            }
        }

        if(mathctimer.milliseconds() > 31000){
            follower.breakFollowing();
            follower.deactivateAllPIDFs();
            niggantroller.intakeEpt(0);
            niggantroller.toShootShooter(false);
        }

        if(mathctimer.milliseconds() < 3500){
            turretController.setTurretMode(AsmitSuriPisya.TurretMode.FIELD_ANGLE);
            turretController.update(follower.getCurrentPath().getLastControlPoint().getPose());
        }else{
            turretController.setTurretMode(AsmitSuriPisya.TurretMode.FIELD_TARGET);
            turretController.update(follower.getCurrentPath().getLastControlPoint().getPose());
        }
        testOp.robotPose = follower.getPose();
        testOp.isAutos = true;

        turretController.setVelocities(follower.getVelocity().getXComponent(),follower.getVelocity().getYComponent(), follower.getAngularVelocity());

        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.addData("Tvalue",follower.getCurrentTValue());
        telemetry.addData("Current RPM: ",niggantroller.getShooterSpeed());
        telemetry.addData("matchTimer: ",mathctimer.milliseconds());
        telemetry.update();
    }

    private void buildPaths() {
        if(!isBlue){
            START_TO_TAKE2 = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Red.Start.CLOSE_GATE_FACED,FieldConstants.Red.Take2.CURVE_TAKE,FieldConstants.Red.Take2.FINAL))
                    .setLinearHeadingInterpolation(FieldConstants.Red.Start.CLOSE_GATE_FACED.getHeading(),FieldConstants.Red.Take2.FINAL.getHeading(),0.8)

                    .build();

            TAKE2_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Red.Take2.FINAL,FieldConstants.Red.Take2.CURVE_SCORE,FieldConstants.Red.SCORE_POSE_GATE_FACED))
                    .setLinearHeadingInterpolation(FieldConstants.Red.Take2.FINAL.getHeading(),FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading(),0.8)
                    .build();

            // GATE GATE

            SCORE_TO_GATE = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Red.Start.CLOSE_GATE_FACED,FieldConstants.Red.Take2.CURVE_TAKE,FieldConstants.Red.GATE_OPEN))
                    .setLinearHeadingInterpolation(FieldConstants.Red.Start.CLOSE_GATE_FACED.getHeading(),FieldConstants.Red.GATE_OPEN.getHeading())

                    .build();

            GATE_OPEN = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.GATE_OPEN,FieldConstants.Red.GATE_TAKE))
                    .setLinearHeadingInterpolation(FieldConstants.Red.GATE_OPEN.getHeading(),FieldConstants.Red.GATE_TAKE.getHeading())

                    .build();

            GATE_TAKE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.GATE_TAKE,FieldConstants.Red.GATE_SOSAT))
                    .setLinearHeadingInterpolation(FieldConstants.Red.GATE_TAKE.getHeading(),FieldConstants.Red.GATE_SOSAT.getHeading())

                    .build();


            GATE_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Red.GATE_SOSAT,FieldConstants.Red.Take2.CURVE_SCORE,FieldConstants.Red.SCORE_POSE_GATE_FACED))
                    .setConstantHeadingInterpolation(FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading())
                    .build();

            GATE_TO_SCORE_LEAVE = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Red.GATE_SOSAT,FieldConstants.Red.Take2.CURVE_SCORE,FieldConstants.Red.SCORE_POSE_LEAVE))
                    .setConstantHeadingInterpolation(FieldConstants.Red.SCORE_POSE_LEAVE.getHeading())
                    .build();


            // TAKE1

            SCORE_TO_TAKE1 = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.SCORE_POSE_GATE_FACED,FieldConstants.Red.Take1.FINAL))
                    .setConstantHeadingInterpolation(FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading())

                    .build();

            TAKE1_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Take1.FINAL,FieldConstants.Red.SCORE_POSE_GATE_FACED))
                    .setConstantHeadingInterpolation(FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading())
                    .build();

            // TAKE3

            SCORE_TO_TAKE3 = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Red.SCORE_POSE_GATE_FACED,FieldConstants.Red.Take3.FINAL_CURVE,FieldConstants.Red.Take3.FINAL))
                    .setConstantHeadingInterpolation(FieldConstants.Red.SCORE_POSE_GATE_FACED.getHeading())

                    .build();

            TAKE3_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Take3.FINAL,FieldConstants.Red.SCORE_POSE_GATE_FACED))
                    .setConstantHeadingInterpolation(FieldConstants.Red.Take3.FINAL.getHeading())

                    .build();

            TAKE3_TO_AFTERAUTO = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Red.Take3.FINAL,FieldConstants.Red.TARGET_AFTER_AUTO))
                    .setConstantHeadingInterpolation(FieldConstants.Red.TARGET_AFTER_AUTO.getHeading())

                    .build();

        }else{
            START_TO_TAKE2 = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Blue.Start.CLOSE_GATE_FACED,FieldConstants.Blue.Take2.CURVE_TAKE,FieldConstants.Blue.Take2.FINAL))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.Start.CLOSE_GATE_FACED.getHeading(),FieldConstants.Blue.Take2.FINAL.getHeading(),0.8)

                    .build();

            TAKE2_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Blue.Take2.FINAL,FieldConstants.Blue.Take2.CURVE_SCORE,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.Take2.FINAL.getHeading(),FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading(),0.8)
                    .build();

            // GATE GATE

            SCORE_TO_GATE = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Blue.Start.CLOSE_GATE_FACED,FieldConstants.Blue.Take2.CURVE_TAKE,FieldConstants.Blue.GATE_OPEN))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.Start.CLOSE_GATE_FACED.getHeading(),FieldConstants.Blue.GATE_OPEN.getHeading())

                    .build();

            GATE_OPEN = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.GATE_OPEN,FieldConstants.Blue.GATE_TAKE))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.GATE_OPEN.getHeading(),FieldConstants.Blue.GATE_TAKE.getHeading())

                    .build();

            GATE_TAKE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.GATE_TAKE,FieldConstants.Blue.GATE_SOSAT))
                    .setLinearHeadingInterpolation(FieldConstants.Blue.GATE_TAKE.getHeading(),FieldConstants.Blue.GATE_SOSAT.getHeading())

                    .build();


            GATE_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Blue.GATE_SOSAT,FieldConstants.Blue.Take2.CURVE_SCORE,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading())
                    .build();


            // TAKE1

            SCORE_TO_TAKE1 = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.SCORE_POSE_GATE_FACED,FieldConstants.Blue.Take1.FINAL))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading())

                    .build();

            TAKE1_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Take1.FINAL,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading())
                    .build();

            // TAKE3

            SCORE_TO_TAKE3 = follower.pathBuilder()
                    .addPath(new BezierCurve(FieldConstants.Blue.SCORE_POSE_GATE_FACED,FieldConstants.Blue.Take3.FINAL_CURVE,FieldConstants.Blue.Take3.FINAL))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.SCORE_POSE_GATE_FACED.getHeading())

                    .build();

            TAKE3_TO_SCORE = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Take3.FINAL,FieldConstants.Blue.SCORE_POSE_GATE_FACED))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.Take3.FINAL.getHeading())

                    .build();

            TAKE3_TO_AFTERAUTO = follower.pathBuilder()
                    .addPath(new BezierLine(FieldConstants.Blue.Take3.FINAL,FieldConstants.Blue.TARGET_AFTER_AUTO))
                    .setConstantHeadingInterpolation(FieldConstants.Blue.TARGET_AFTER_AUTO.getHeading())

                    .build();

        }



    }
}