package org.firstinspires.ftc.teamcode.Utils.Components;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class asmServo {
    private Servo servo = null;
    private double maxPos = 0.7;
    private double minPos = 0.2;

    private double pos = 0.5;

    public asmServo(String servoName, HardwareMap hardwareMap, double maxPos, double minPos, double targetPos, Servo.Direction direction) {
        this.servo = hardwareMap.get(Servo.class, servoName);
        this.maxPos = maxPos;
        this.minPos = minPos;
        this.pos = targetPos;
        this.servo.setDirection(direction);
        this.servo.setPosition(this.pos);
    }

    public void setConstraints(double maxPos, double minPos) {
        this.maxPos = maxPos;
        this.minPos = minPos;
    }

    public void setPositionPerc(double pos) {
        this.pos = pos;
        double range = this.maxPos - this.minPos; // 0.5
        servo.setPosition(this.minPos + (range * this.pos));// 0.2 + 0.5 * 0.1
    }

    public double getMaxPos() {
        return this.maxPos;
    }

    public Servo getServo() {
        return this.servo;
    }
}