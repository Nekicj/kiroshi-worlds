package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import com.pedropathing.follower.Follower;
import com.pedropathing.paths.PathChain;
import java.util.function.BooleanSupplier;

public class MoveWithCheckAction extends AutoAction {
    private final Follower follower;
    private final PathChain path;
    private final BooleanSupplier condition;
    private final Runnable onCondition;
    private boolean conditionTriggered = false;
    private boolean started = false;

    public MoveWithCheckAction(Follower follower, PathChain path,
                               BooleanSupplier condition, Runnable onCondition) {
        this.follower = follower;
        this.path = path;
        this.condition = condition;
        this.onCondition = onCondition;
    }

    @Override
    public void start() {
        follower.followPath(path);
        started = true;
        conditionTriggered = false;
    }

    @Override
    public void update() {
        if (!started) return;
        if (!conditionTriggered && condition.getAsBoolean()) {
            conditionTriggered = true;
            onCondition.run();
        }
    }

    @Override
    public boolean isFinished() {
        return started && !follower.isBusy();
    }

    @Override
    public void end() {
    }
}
