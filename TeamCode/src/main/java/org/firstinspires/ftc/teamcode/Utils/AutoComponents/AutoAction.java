package org.firstinspires.ftc.teamcode.Utils.AutoComponents;

import com.qualcomm.robotcore.util.ElapsedTime;

public abstract class AutoAction {
    public abstract void start();
    public abstract void update();
    public abstract boolean isFinished();
    public void end() {}
}