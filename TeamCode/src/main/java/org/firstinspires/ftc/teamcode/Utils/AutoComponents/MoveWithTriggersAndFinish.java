package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import com.pedropathing.follower.Follower;
import com.pedropathing.paths.PathChain;
import java.util.ArrayList;
import java.util.List;

public class MoveWithTriggersAndFinish extends AutoAction {
    private final Follower follower;
    private final PathChain path;
    private final double finishTValue;
    private final List<Trigger> triggers = new ArrayList<>();
    private boolean finished = false;
    private boolean started = false;

    private static class Trigger {
        double tValue;
        Runnable action;
        boolean fired = false;
        Trigger(double tValue, Runnable action) {
            this.tValue = tValue;
            this.action = action;
        }
    }

    public MoveWithTriggersAndFinish(Follower follower, PathChain path, double finishTValue) {
        this.follower = follower;
        this.path = path;
        this.finishTValue = finishTValue;
    }


    public void addTrigger(double tValue, Runnable action) {
        triggers.add(new Trigger(tValue, action));
    }

    @Override
    public void start() {
        follower.followPath(path);
        started = true;
        finished = false;
        for (Trigger t : triggers) t.fired = false;
    }

    @Override
    public void update() {
        if (!started) return;

        double currentT = follower.getCurrentTValue();

        for (Trigger t : triggers) {
            if (!t.fired && currentT >= t.tValue) {
                t.fired = true;
                t.action.run();
            }
        }

        if (currentT >= finishTValue) {
            finished = true;
        }
    }

    @Override
    public boolean isFinished() {
        return started && finished;
    }

    @Override
    public void end() {
    }
}
