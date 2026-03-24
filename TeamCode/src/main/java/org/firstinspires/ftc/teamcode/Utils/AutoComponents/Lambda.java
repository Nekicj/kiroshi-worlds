package org.firstinspires.ftc.teamcode.Utils.AutoComponents;


public class Lambda extends AutoAction {
    private Runnable runnable;
    private boolean executed = false;

    public Lambda(Runnable runnable) {
        this.runnable = runnable;
    }

    @Override
    public void start() {
        runnable.run();
        executed = true;
    }

    @Override
    public void update() {}

    @Override
    public boolean isFinished() {
        return executed;
    }
}