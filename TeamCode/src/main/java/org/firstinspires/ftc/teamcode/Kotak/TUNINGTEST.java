package org.firstinspires.ftc.teamcode.Kotak;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Controllers.Niggantroller;
import org.firstinspires.ftc.teamcode.Controllers.ShooterController;
import org.firstinspires.ftc.teamcode.Utils.Components.asmConfig;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Config
@Disabled
@Autonomous(name= "TUNNIG",group = "comp")
public class TUNINGTEST extends OpMode {
    private enum PathStates{
        START(new Pose(0, 72, 0)),

        SCORE_DRIVE(new Pose(0,0,0)),
        SCORE_2_TO_GATE_START(new Pose(0,0,0)),
        GATE_START_TO_OPEN(new Pose(0,0,0)),

        TO_SCORE_1(new Pose(0,0,0)),
        SCORE_1(new Pose(0,0,0)),

        TAKING_1(new Pose(0,0,0)),
        TO_SCORE_2(new Pose(0,0,0)),
        START2_TO_FINAL2(new Pose(0,0,0)),
        SCORE_2(new Pose(0,0,0)),



        TO_GATE_OPEN_1(new Pose(0,0,0)),
        SCORE_2_TO_START3(new Pose(0,0,0)),
        GATE_WAIT_1(new Pose(0,0,0)),
        GATE_TAKE(new Pose(0,0,0)),
        GATE_WAIT_TAKE_1(new Pose(0,0,0)),

        FINAL2_TO_START2(new Pose(0,0,0)),

        TO_SCORE_3(new Pose(0,0,0)),
        SCORE_3(new Pose(0,0,0)),

        GATE_TAKE_TO_START_0(new Pose(0,0,0)),
        SCORE_3_TO_START4(new Pose(0,0,0)),
        TO_GATE_OPEN_2(new Pose(0,0,0)),
        GATE_WAIT_TAKE_2(new Pose(0,0,0)),
        GATE_TAKE_2_TO_START_0(new Pose(0,0,0)),

        TAKE_3_TO_SCORE(new Pose(0,0,0)),
        TO_GATE(new Pose(0,0,0)),
        TO_TAKING_3(new Pose(0,0,0)),
        TAKING_3(new Pose(0,0,0)),
        TO_SCORE_4(new Pose(0,0,0)),
        SCORE_4(new Pose(0,0,0)),

        TO_TAKE_4(new Pose(0,0,0)),

        TO_GATE_1(new Pose(0,0,0)),
        GATE_WAIT(new Pose(0,0,0)),
        GATE_TO_GATE_1(new Pose(0,0,0)),
        GATE(new Pose(0,0,0)),
        GATE_WAIT_2(new Pose(0,0,0)),

        TO_SCORE_5(new Pose(0,0,0)),
        SCORE_5(new Pose(0,0,0)),


        TO_GATE_2(new Pose(0,0,0)),
        GATE_WAIT2(new Pose(0,0,0)),
        GATE_TO_GATE_2(new Pose(0,0,0)),
        GATE2(new Pose(0,0,0)),
        GATE_WAIT_3(new Pose(0,0,0)),

        TO_SCORE_6(new Pose(0,0,0)),
        SCORE_6(new Pose(0,0,0)),


        PARKING(new Pose(0,0,0)),

        ;

        final Pose finalPose;
        PathStates(Pose finalPose){
            this.finalPose = finalPose;
        }
    }

    public static double shootingTime = 750;

    public static double turretBlue = 207;

    public static double GATE_1_WAIT_OPEN = 150;
    public static double GATE_2_WAIT_OPEN = 400;
    public static double GATE_3_WAIT_OPEN = 400;

    public static double GATE_1_WAIT_TAKE = 2000;
    public static double GATE_2_WAIT_TAKE = 2000;
    public static double GATE_3_WAIT_TAKE = 2000;

    private double counter = 0;

    private Follower follower;
    private boolean isBlue = false;
    private Niggantroller niggantroller;
    private ElapsedTime actionTimer;
    private ElapsedTime matchTimer ;

    private PathChain START_TO_SCORE // 1 score
            , SCORE1_TO_START2, START2_TO_FINAL2, FINAL2_TO_START2,START2_TO_SCORE2, // 1 taking from second line
             SCORE_2_TO_START3, START3_TO_GATE1,GATE_TAKE // 2 taking from gate(1)
            , GATE_TAKE_TO_START_0,START_0_TO_SCORE_3,
                SCORE_2_TO_GATE_START,GATE_START_TO_OPEN,GATE_TAKE_TO_SCORE,
            SCORE_TO_TAKE1,TAKE1_TO_SCORE_4,
            TO_PARKING,START_TO_PARKING;
    ;


    private void buildPaths(){
        START_TO_PARKING = follower.pathBuilder()
                .addPath(new BezierLine(new Pose(0,0,0),new Pose(40,0,0)))
                .setLinearHeadingInterpolation(0,0,1)

                .addPath(new BezierLine(new Pose(40,0,0),new Pose(40,30,0)))
                .setLinearHeadingInterpolation(0,0,1)

                .addPath(new BezierLine(new Pose(40,30,0),new Pose(0,0,0)))
                .setLinearHeadingInterpolation(0,0,1)


                .build();

    }


    private void updatePaths(){



        switch (pathState){
            case START:
                if(follower.getCurrentPath().getPathEndTValueConstraint() < 0.9){

//                    setPathState(PathStates.TO_SCORE_1);
//                    turretController.setFieldAngleTarget(asmConfig.targetTurretLongFieldCentricBlue);
//                    turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.FIELD_ANGLE);
                    counter += 1;
                    follower.followPath(START_TO_PARKING);
                }
                break;
        }
    }

    public void init(){

        isBlue = asmConfig.isBlue;


        niggantroller = new Niggantroller(hardwareMap,telemetry);

        follower = Constants.createFollower(hardwareMap);
        if(isBlue){
            niggantroller.setShooterVelocity(asmConfig.motorVelocityLong);
            follower.setStartingPose(new Pose(0,0,0));
            follower.setPose(new Pose(0,0,0));
            niggantroller.setDirectionPos(ShooterController.servoLong);
//            turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.ROBOT_RELATIVE);
//                    turretController.setFieldAngleTarget(270);
//            turretController.setRobotRelativeAngle(0);;
        }else{
            niggantroller.setShooterVelocity(asmConfig.motorVelocityLong);
            follower.setStartingPose(new Pose(0,0,0));
            niggantroller.setDirectionPos(ShooterController.servoLong);
            follower.setPose(new Pose(0,0,0));
//            turretController.setTurretMode(TurretControllerLLHeadTrack.TurretMode.ROBOT_RELATIVE);
//                    turretController.setFieldAngleTarget(270);
//            turretController.setRobotRelativeAngle(0);;
        }
        follower.update();

        actionTimer = new ElapsedTime();
        matchTimer = new ElapsedTime();
        matchTimer.reset();
        actionTimer.reset();
        setPathState(PathStates.START);

        niggantroller.setDirectionPos(ShooterController.servoClose);

        buildPaths();

    }

    PathStates pathState = PathStates.START;
    private void setPathState(PathStates state){
        pathState = state;
        actionTimer.reset();
    }

    public void init_loop(){
        telemetry.addData("isBlue",isBlue);
        telemetry.addData("heading: ",follower.getPose().getHeading());
        telemetry.addData("x: ",follower.getPose().getX());
        telemetry.addData("y: ",follower.getPose().getY());

        telemetry.update();

        follower.update();
    }



    public void loop(){
        updatePaths();
        niggantroller.setDirectionPos(ShooterController.servoLong);



        follower.update();

        niggantroller.update(false);
        telemetry.addData("x: ",follower.getPose().getX());
        telemetry.addData("y: ",follower.getPose().getY());
        telemetry.addData("heading: ",follower.getPose().getHeading());
        telemetry.addData("state: ",pathState);
        telemetry.addData("busy: ",follower.isBusy());
        telemetry.addData("T value:",follower.getCurrentTValue());
        telemetry.addData("T: ",follower.getCurrentPath().getPathEndTValueConstraint());
        telemetry.update();

    }

}
