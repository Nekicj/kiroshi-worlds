package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import com.pedropathing.follower.Follower;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.util.ElapsedTime;

public class MoveUntilTime extends AutoAction {
    private final Follower follower;
    private final PathChain path;
    private final double maxTimeSeconds;
    private final Double triggerTValue;
    private final ElapsedTime timer = new ElapsedTime();
    private boolean started = false;
    private boolean finishedByTValue = false;

    public MoveUntilTime(Follower follower, PathChain path,
                         double maxTimeSeconds, Double triggerTValue) {
        this.follower = follower;
        this.path = path;
        this.maxTimeSeconds = maxTimeSeconds;
        this.triggerTValue = triggerTValue;
    }

    @Override
    public void start() {
        follower.followPath(path);
        timer.reset();
        started = true;
        finishedByTValue = false;
    }

    @Override
    public void update() {
        if (!started) return;
        if (triggerTValue != null && !finishedByTValue && follower.isBusy()) {
            if (follower.getCurrentTValue() >= triggerTValue) {
                finishedByTValue = true;
            }
        }
    }

    @Override
    public boolean isFinished() {
        if (!started) return false;
        if (finishedByTValue) return true;
        return timer.seconds() >= maxTimeSeconds;
    }

    @Override
    public void end() {
        follower.breakFollowing();
    }
}