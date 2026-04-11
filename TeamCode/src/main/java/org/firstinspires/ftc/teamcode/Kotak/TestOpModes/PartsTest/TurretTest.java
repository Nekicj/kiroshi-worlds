package org.firstinspires.ftc.teamcode.Kotak.TestOpModes.PartsTest;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Components.asmServoEx;

@Config
@TeleOp(name="Servo Turret Test",group = "Test")
public class TurretTest extends LinearOpMode {



    private asmServoEx turretServoLeft = null;
    private asmServoEx turretServoRight = null;
    public static double rightPos = 0.5;
    public static double leftPos = 0.5;
    public static double offsetLeft = 0;

    @Override
    public void runOpMode() {

        turretServoRight = new asmServoEx(hardwareMap.servo.get("rightTurret"));
        turretServoRight.setPwmRange(400,2600);
        turretServoRight.setDirection(Servo.Direction.FORWARD);

        turretServoLeft = new asmServoEx(hardwareMap.servo.get("leftTurret"));
        turretServoLeft.setPwmRange(400,2600);
        turretServoLeft.setDirection(Servo.Direction.FORWARD);


        waitForStart();
        while(opModeIsActive()){
            turretServoLeft.setPosition(leftPos + offsetLeft);
            turretServoRight.setPosition(rightPos);
            if(gamepad1.rightBumperWasPressed()){
                rightPos += 0.005;
                leftPos += 0.005;
            }
            if(gamepad1.leftBumperWasPressed()){
                rightPos -= 0.005;
                leftPos -= 0.005;
            }

            if(gamepad1.right_trigger > 0.15){
                rightPos +=0.001;
                leftPos += 0.001;
            }

            if(gamepad1.left_trigger > 0.15){
                rightPos -= 0.001;
                leftPos -= 0.001;
            }

            if(rightPos > 1){
                rightPos = 1;
            }
            if(rightPos < 0){
                rightPos = 0;
            }


            telemetry.addData("turret: ", rightPos);
            telemetry.update();




        }

    }
}
