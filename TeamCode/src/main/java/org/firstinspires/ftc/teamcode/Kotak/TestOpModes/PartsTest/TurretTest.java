package org.firstinspires.ftc.teamcode.Kotak.TestOpModes.PartsTest;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Components.asmServoEx;

@Config
@TeleOp(name="Servo Turret Test",group = "Test")
public class TurretTest extends LinearOpMode {



    private asmServoEx turretServoLeft = null;
    private asmServoEx turretServoRight = null;
    public static double turretPos = 0.895;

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
            turretServoLeft.setPosition(turretPos);
            turretServoRight.setPosition(turretPos);
            if(gamepad1.rightBumperWasPressed()){
                turretPos += 0.005;
            }
            if(gamepad1.leftBumperWasPressed()){
                turretPos -= 0.005;
            }

            if(gamepad1.right_trigger > 0.15){
                turretPos+=0.001;
            }

            if(gamepad1.left_trigger > 0.15){
                turretPos -= 0.001;
            }

            if(turretPos > 1){
                turretPos = 1;
            }
            if(turretPos < 0){
                turretPos = 0;
            }


            telemetry.addData("turret: ",turretPos);
            telemetry.update();




        }

    }
}
