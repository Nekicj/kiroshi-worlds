package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class FieldConstants {

    public static class Red {
        public static class Start {
            public static final Pose CLOSE_GATE_FACED = new Pose(34.7,0.9,0);
        }

        public static final Pose SCORE_POSE_GATE_FACED = new Pose(5.83, -43.7, 0);
        public static final Pose SCORE_POSE_LEAVE = new Pose(0, -35.7, 0);

        public static class Take1 {
            public static final Pose FINAL = new Pose(46.5, -38.17, 0);
        }

        public static class Take2 {
            public static final Pose CURVE_TAKE = new Pose(-45.67,-72.2,0);
            public static final Pose CURVE_SCORE = new Pose(5.83,-72.2,0);
            public static final Pose FINAL = new Pose(57.5, -69.67676767, 0);
        }

        public static class Take3 {
            public static final Pose FINAL = new Pose(55, -90, 0);
            public static final Pose FINAL_CURVE = new Pose(0, -101, 0);
        }

        public static final Pose GATE_OPEN = new Pose(51.5, -61.6, 0.55);
        public static final Pose GATE_TAKE = new Pose(53.5,-72.4,1.04);
        public static final Pose GATE_SOSAT = new Pose(52.5,-61.3,0.4);

        public static final Pose TARGET_AFTER_AUTO = new Pose(48.28,-46.02,0);


        public static final Pose GOAL_POSE = new Pose(57,9,0);
    }







    // BLUEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEe=========================


    public static class Blue {
        public static class Start {
            public static final Pose CLOSE_GATE_FACED = new Pose(34.7, -0.9, 0);
        }

        public static final Pose SCORE_POSE_GATE_FACED = new Pose(5.83, 43.7, 0);
        public static final Pose SCORE_POSE_LEAVE = new Pose(0, 35.7, 0);

        public static class Take1 {
            public static final Pose FINAL = new Pose(46.5, 38.17, 0);
        }

        public static class Take2 {
            public static final Pose CURVE_TAKE = new Pose(-45.67, 72.2, 0);
            public static final Pose CURVE_SCORE = new Pose(5.83, 72.2, 0);
            public static final Pose FINAL = new Pose(57.5, 69.67676767, 0);
        }

        public static class Take3 {
            public static final Pose FINAL = new Pose(55, 90, 0);
            public static final Pose FINAL_CURVE = new Pose(0, 101, 0);
        }

        public static final Pose GATE_OPEN = new Pose(51.5, 61.6, -0.55);
        public static final Pose GATE_TAKE = new Pose(53.5, 72.4, -1.04);
        public static final Pose GATE_SOSAT = new Pose(52.5, 61.3, -0.4);

        public static final Pose TARGET_AFTER_AUTO = new Pose(48.28, 46.02, 0);


        public static final Pose GOAL_POSE = new Pose(57, -9, 0);
    }

}