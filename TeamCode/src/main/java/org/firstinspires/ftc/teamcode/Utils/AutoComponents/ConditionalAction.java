package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import java.util.function.BooleanSupplier;

public class ConditionalAction extends AutoAction {
    private BooleanSupplier condition;
    private AutoAction action;
    private boolean actionStarted = false;
    private boolean finished = false;

    public ConditionalAction(BooleanSupplier condition, AutoAction action) {
        this.condition = condition;
        this.action = action;
    }

    @Override
    public void start() {
        if (condition.getAsBoolean()) {
            action.start();
            actionStarted = true;
        } else {
            finished = true;
        }
    }

    @Override
    public void update() {
        if (actionStarted && !action.isFinished()) {
            action.update();
        } else if (actionStarted && action.isFinished()) {
            finished = true;
            action.end();
        }
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public void end() {
        if (actionStarted) action.end();
    }
}