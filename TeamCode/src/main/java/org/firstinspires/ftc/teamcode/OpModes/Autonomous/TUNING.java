package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Utils.AutoComponents.AutoAction;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.Lambda;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.MoveAction;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.MoveUntilTValue;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.MoveUntilTime;
import org.firstinspires.ftc.teamcode.Utils.AutoComponents.WaitAction;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.LinkedList;
import java.util.Queue;

@Autonomous(name = "PISYA", group = "comp")
public class TUNING extends OpMode {
    private Follower follower;
    private Queue<AutoAction> actions = new LinkedList<>();
    private AutoAction currentAction = null;

    private PathChain START_TO_PARKING,MIDDLE,END;

    @Override
    public void init() {
//        isBlue = amConfig.isBlue;
        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(0, 0, 0));
        follower.setPose(new Pose(0, 0, 0));
        follower.setMaxPower(1);

        buildPaths();

        actions.add(moveToTValue(START_TO_PARKING,0.9));
        actions.add(moveToTValue(MIDDLE,0.9));
        actions.add(new Lambda(()-> {

        }));
        actions.add(moveToTValue(END,0.9));
        actions.add(new MoveUntilTime(follower,START_TO_PARKING,2.0,null));
        actions.add(wait(0.2));

        nextAction();
    }

    private AutoAction moveTo(PathChain path) {
        return new MoveAction(follower, path);
    }

    private AutoAction moveToTValue(PathChain path,double Tvalue) {
        return new MoveUntilTValue(follower, path,Tvalue);
    }

    private AutoAction wait(double seconds) {
        return new WaitAction(seconds);
    }

//    private AutoAction shoot(double seconds) {
//        return new ShootAction(niggantroller, seconds);
//    }

    private void nextAction() {
        if (!actions.isEmpty()) {
            currentAction = actions.poll();
            currentAction.start();
        } else {
            currentAction = null;
        }
    }

    @Override
    public void loop() {
        follower.update();

        if (currentAction != null) {
            currentAction.update();
            if (currentAction.isFinished()) {
                currentAction.end();
                nextAction();
            }
        }

        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.addData("Tvalue",follower.getCurrentTValue());
        telemetry.addData("PathCompletion",follower.getPathCompletion());
        if(follower.getCurrentPath().getDistanceRemaining() > follower.getCurrentPath().length() - (follower.getCurrentPath().length() * 0.1)){
            telemetry.addData("is 0.9:",true);
        }else{
            telemetry.addData("is 0.9:",false);
        }
        telemetry.addData("Distance Remaining: ",follower.getCurrentPath().getDistanceRemaining());
        telemetry.addData("Path Distance: ",follower.getCurrentPath().length());
        telemetry.addData("currentAction", currentAction != null ? currentAction.getClass().getClass() : "none");
        telemetry.update();
    }

    private void buildPaths() {
        START_TO_PARKING = follower.pathBuilder()
                .addPath(new BezierCurve(new Pose(0,0,0), new Pose(40,0,0),new Pose(40,40,0)))
                .setTangentHeadingInterpolation()
                .build();

        MIDDLE = follower.pathBuilder()
                .addPath(new BezierLine(new Pose(40,40,0), new Pose(70,20,0)))
                .setTangentHeadingInterpolation().build();

        END = follower.pathBuilder()
                .addPath(new BezierLine(new Pose(70,20,0), new Pose(0,0,0)))
                .setLinearHeadingInterpolation(0,0,1)
                .build();
    }
}