package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Controllers.Niggantroller;

public class ShootAction extends AutoAction {
    private Niggantroller niggantroller;
    private long durationMs;
    private ElapsedTime timer = new ElapsedTime();
    private boolean started = false;

    public ShootAction(Niggantroller n, double seconds) {
        this.niggantroller = n;
        this.durationMs = (long)(seconds * 1000);
    }

    @Override
    public void start() {
        niggantroller.shootBall(true);
        timer.reset();
        started = true;
    }

    @Override
    public void update() {}

    @Override
    public boolean isFinished() {
        return started && timer.milliseconds() > durationMs;
    }

    @Override
    public void end() {
        niggantroller.shootBall(false);
    }
}
