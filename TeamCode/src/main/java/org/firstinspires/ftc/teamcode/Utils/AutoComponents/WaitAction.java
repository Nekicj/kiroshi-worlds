package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import com.qualcomm.robotcore.util.ElapsedTime;

public class WaitAction extends AutoAction {
    private ElapsedTime timer = new ElapsedTime();
    private long waitTimeMs;

    public WaitAction(double seconds) {
        this.waitTimeMs = (long)(seconds * 1000);
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void update() {}

    @Override
    public boolean isFinished() {
        return timer.milliseconds() > waitTimeMs;
    }
}