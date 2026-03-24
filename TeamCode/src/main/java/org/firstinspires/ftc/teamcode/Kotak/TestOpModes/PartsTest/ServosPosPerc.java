package org.firstinspires.ftc.teamcode.Kotak.TestOpModes.PartsTest;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Components.asmServo;

@Config
@Disabled
@TeleOp(name= "percServoCal",group = "3")
public class ServosPosPerc extends LinearOpMode {
    private asmServo stopper,ramp,r_angle;

    public static double stopperMaxpos = 1;
    public static double stopperMinpos = 0;

    public static double rampMaxpos = 1;
    public static double rampMinpos = 0;

    public static double angleMaxpos = 0.88;
    public static double angleMinpos = 0.08;



    public static double stopperPos = 0;
    public static double rampPos = 0;
    public static double anglePos = 0;

    @Override
    public void runOpMode(){
//        stopper = new asmServo("stopper",hardwareMap,stopperMaxpos,stopperMinpos,stopperPos, Servo.Direction.FORWARD);
//        ramp = new asmServo("ramp",hardwareMap,rampMaxpos,rampMinpos,rampPos, Servo.Direction.FORWARD);
        r_angle = new asmServo("r_angle",hardwareMap,angleMaxpos,angleMinpos,anglePos, Servo.Direction.REVERSE);

        waitForStart();

        while(opModeIsActive()){
            if(gamepad1.y){
//                ramp.setPositionPerc(rampPos);
            }

            if(gamepad1.b){
//                stopper.setPositionPerc(stopperPos);
            }

            if (gamepad1.a) {
                r_angle.setPositionPerc(anglePos);
            }

        }
    }
}
