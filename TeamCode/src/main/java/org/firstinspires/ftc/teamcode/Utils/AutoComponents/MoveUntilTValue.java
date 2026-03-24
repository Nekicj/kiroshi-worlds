package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import com.pedropathing.follower.Follower;
import com.pedropathing.paths.PathChain;

public class MoveUntilTValue extends AutoAction {
    private final Follower follower;
    private final PathChain path;
    private final double targetTValue;
    private boolean started = false;

    public MoveUntilTValue(Follower follower, PathChain path, double targetTValue) {
        this.follower = follower;
        this.path = path;
        this.targetTValue = targetTValue;
    }

    @Override
    public void start() {
        follower.followPath(path,true);
        started = true;
    }

    @Override
    public void update() {}

    @Override
    public boolean isFinished() {
        return started  && follower.getCurrentTValue() >= targetTValue;
    }

    @Override
    public void end() {

    }
}
