package org.firstinspires.ftc.teamcode.Utils.Components;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.PwmControl;


public class asmServoEx {
    private ServoImplEx servo;

    public asmServoEx(Servo servo) {
        if (servo instanceof ServoImplEx) {
            this.servo = (ServoImplEx) servo;
        } else {
            throw new IllegalArgumentException("servoEx not found");
        }
    }

    public void setPwmRange(int minPwm, int maxPwm) {
        servo.setPwmRange(new PwmControl.PwmRange(minPwm, maxPwm));
    }

    public void setPosition(double position) {
        servo.setPosition(position);
    }

    public void setDirection(Servo.Direction direction){
        servo.setDirection(direction);
    }

    public void pwmDisable(){
        servo.setPwmDisable();
    }

    public void pwmEnable(){
        servo.setPwmEnable();
    }

    public double getPosition() {
        return servo.getPosition();
    }
}