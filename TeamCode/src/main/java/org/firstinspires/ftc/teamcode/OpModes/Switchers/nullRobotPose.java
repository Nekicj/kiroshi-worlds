//package org.firstinspires.ftc.teamcode.OpModes.Switchers;
//
//import com.pedropathing.geometry.Pose;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//
//import org.firstinspires.ftc.teamcode.OpModes.TeleOp.hzOp;
//import org.firstinspires.ftc.teamcode.Utils.amConfig;
//
//@TeleOp(name = "Null robot Pose",group = "2")
//public class nullRobotPose extends OpMode {
//    @Override
//    public void init(){
//        if(amConfig.isBlue){
//            hzOp.robotPose = new Pose(0,0,Math.toRadians(-90));
//        }else{
//            hzOp.robotPose = new Pose(0,0,Math.toRadians(90));
//        }
//    }
//
//    @Override
//    public void loop(){
//        requestOpModeStop();
//    }
//}
