package org.firstinspires.ftc.teamcode.Kotak.GyroPID;//думаю ты поймешь все что это зхначит, посмотри на превью того видео там все изображено
//надеюсь я правильно все пон джига, надеюсь помог

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class ShooterConstants {
    //https://youtu.be/oSVNTER_37A?si=0jj3ph91wHcxeurl 5 минута 22 секунды
    public static Pose GOAl_pose_red = new Pose(

    );
    public static Pose GOAl_pose_blue = GOAl_pose_red.mirror();
    public static double SCORE_HEIGHT= 0.1; //в инчах
    public static double SCORE_ANGLE = Math.toRadians(-30);
    public static double PASS_THROUGHT_POINT_RADIUS = -1; //В ИНЧАХ
    public static double MIN_HOOD_ANGLE = 10//НАПИШИ
    ; 
    public static double MAX_HOOD_ANGLE = 30;
}