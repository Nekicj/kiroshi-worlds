package org.firstinspires.ftc.teamcode.Kotak.TestOpModes.PartsTest;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Components.asmServoEx;

@Disabled
@TeleOp(name = "pwmTest", group = "Test")
public class turretServoTest extends OpMode {
    private asmServoEx axonServo;
    private asmServoEx axonServoRight;

    @Override
    public void init() {
        Servo rawServo = hardwareMap.servo.get("leftTurret");
        axonServo = new asmServoEx(rawServo);
        axonServo.setPwmRange(500, 2500);

        Servo rawServo2 = hardwareMap.servo.get("rightTurret");
        axonServoRight = new asmServoEx(rawServo2);
        axonServoRight.setPwmRange(500, 2500);
    }

    @Override
    public void loop() {
        if(gamepad1.dpad_left){
            axonServo.setPosition(0);
            axonServoRight.setPosition(0);
        }

        if(gamepad1.dpad_up){
            axonServo.setPosition(0.5);
            axonServoRight.setPosition(0.5);
        }

        if(gamepad1.dpad_right){
            axonServo.setPosition(1);
            axonServoRight.setPosition(1);
        }


    }
}