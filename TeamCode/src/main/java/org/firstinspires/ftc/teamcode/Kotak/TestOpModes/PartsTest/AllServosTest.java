package org.firstinspires.ftc.teamcode.Kotak.TestOpModes.PartsTest;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Components.asmServoEx;

@Config

@TeleOp(name="Servos Test",group = "Test")
public class AllServosTest extends LinearOpMode {

    private Servo stopper = null;
    private Servo r_angle = null;

    private asmServoEx turretServoLeft = null;
    private asmServoEx turretServoRight = null;

    public static double servostopper= 0.8;

    public static double servoAngle = 0.5;
    public static double intakeServos = 0.5;

    public static double turretPos = 0.5;

    @Override
    public void runOpMode() throws InterruptedException {

        stopper = hardwareMap.get(Servo.class,"stopper");
        r_angle = hardwareMap.get(Servo.class,"r_angle");
        r_angle.setDirection(Servo.Direction.REVERSE);

        turretServoRight = new asmServoEx(hardwareMap.servo.get("rightTurret"));
        turretServoRight.setPwmRange(400,2600);
        turretServoRight.setDirection(Servo.Direction.FORWARD);

        turretServoLeft = new asmServoEx(hardwareMap.servo.get("leftTurret"));
        turretServoLeft.setPwmRange(400,2600);
        turretServoLeft.setDirection(Servo.Direction.FORWARD);


        waitForStart();
        while(opModeIsActive()){

            if(gamepad1.b){
                stopper.setPosition(servostopper);
            }

            if (gamepad1.a) {
                r_angle.setPosition(servoAngle);
            }


                turretServoLeft.setPosition(turretPos);
                turretServoRight.setPosition(turretPos);





        }

    }
}
