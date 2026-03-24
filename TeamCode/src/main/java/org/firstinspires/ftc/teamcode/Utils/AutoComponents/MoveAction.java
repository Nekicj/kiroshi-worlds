package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import com.pedropathing.follower.Follower;
import com.pedropathing.paths.PathChain;

public class MoveAction extends AutoAction {
    private Follower follower;
    private PathChain path;
    private boolean started = false;

    public MoveAction(Follower follower, PathChain path) {
        this.follower = follower;
        this.path = path;
    }

    @Override
    public void start() {
        follower.followPath(path);
        started = true;
    }

    @Override
    public void update() {
    }

    @Override
    public boolean isFinished() {
        return started && !follower.isBusy();
    }
}
