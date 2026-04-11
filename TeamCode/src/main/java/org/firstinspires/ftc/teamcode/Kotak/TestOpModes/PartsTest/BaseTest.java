package org.firstinspires.ftc.teamcode.Kotak.TestOpModes.PartsTest;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;


@TeleOp(name = "Base test",group = "Test")
public class BaseTest extends LinearOpMode {

    DcMotor Lfront = null;
    DcMotor Rfront = null;
    DcMotor Rback = null;
    DcMotor Lback = null;


    @Override
    public void runOpMode(){

        Lfront = hardwareMap.get(DcMotor.class,"lfd");
        Rfront = hardwareMap.get(DcMotor.class,"rfd");
        Lback = hardwareMap.get(DcMotor.class,"lbd");
        Rback = hardwareMap.get(DcMotor.class,"rbd");

        Lfront.setDirection(DcMotorSimple.Direction.FORWARD);
        Rfront.setDirection(DcMotorSimple.Direction.FORWARD);
        Lback.setDirection(DcMotorSimple.Direction.FORWARD);
        Rback.setDirection(DcMotorSimple.Direction.FORWARD);

        Lfront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        Rfront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        Lback.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        Rback.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        waitForStart();
        while(opModeIsActive()){
            if(gamepad1.right_trigger > 0.15){
                Lfront.setPower(1);
            }else{

            }

            if(gamepad1.right_bumper){
                Rfront.setPower(1);
            }else{

            }

            if(gamepad1.left_trigger > 0.15){
                Lback.setPower(1);
            }else{

            }

            if(gamepad1.left_bumper){
                Rback.setPower(1);
            }else{

            }




        }
    }
}
