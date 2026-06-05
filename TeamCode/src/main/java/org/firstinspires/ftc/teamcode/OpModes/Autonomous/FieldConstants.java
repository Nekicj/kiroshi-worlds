package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class FieldConstants {

    public static class Red {
        public static class Start {
            public static final Pose CLOSE_GATE_FACED = new Pose(37.83, -0.37, 0);
            public static final Pose CLOSE_LEGAL = new Pose(36.96, 0.43, 0);
        }

        public static final Pose SCORE_POSE_GATE_FACED = new Pose(2.8,-40.7, 0);
        public static final Pose SCORE_POSE_GATE_FACED_IN_ZONE = new Pose(2.8,-20.7, 0);
        public static final Pose SCORE_POSE_LEAVE = new Pose(0, -35.7, 0);

        public static class Take1 {
            public static final Pose FINAL = new Pose(46, -41.4, 0);
            public static final Pose FINAL_TO_GATE = new Pose(26, -48.4, 0);
        }

        public static class Take2 {
            public static final Pose CURVE_TAKE = new Pose(-25.67, -70.2, 0);
            public static final Pose CURVE_SCORE = new Pose(5.83, -75.2, 0);
            public static final Pose FINAL = new Pose(57, -69, 0);
            public static final Pose START = new Pose(15, -69, 0);
        }

        public static class Take3 {
            public static final Pose FINAL = new Pose(56, -88.4, 0);
            public static final Pose FINAL_CURVE = new Pose(-2, -104.5, 0);
        }

        public static final Pose GATE_OPEN = new Pose(53, -62.6, 0.5);
        public static final Pose GATE_TAKE = new Pose(55,-73.4,1.04);
        public static final Pose GATE_SOSAT = new Pose(55,-66.7,1.04);
        public static final Pose GATE_OPEN_FAR = new Pose(60,-58,0);



        public static final Pose GATE_OPEN_FAR_GATE = new Pose(60, -48.38, 0);
        public static final Pose GATE_OPEN_FAR_CURVE = new Pose(42,-58,0);

        public static final Pose GATE_GAY = new Pose(48.8,-63.95,0.6);

        public static final Pose TARGET_AFTER_AUTO = new Pose(44.5, -37.42, 0);


        public static final Pose GOAL_POSE = new Pose(58.01, 10.3, 0);


        public static class Long {
            public static final Pose START = new Pose(-2.4, -106.98, 0);
            public static final Pose SCORE_POSE = new Pose(8.76, -110.6, 0);

            public static class Human {
                public static final Pose HUMAN_FINAL = new Pose(53.34, -116.63, 0);
                public static final Pose HUMAN_LEFT = new Pose(48.34, -112, 0.6);
                public static final Pose HUMAN_RIGHT = new Pose(48.34, -119, -0.6);
            }

            public static class Take3 {
                public static final Pose FINAL = new Pose(58, -87, 0);
                public static final Pose FINAL_CURVE = new Pose(0, -80.68, 0);
            }

            public static class Take {
                public static final Pose FINAL = new Pose(51, -115, 0);
                public static final Pose FINAL_TO_TAKE = new Pose(52.04, -112.69, 1.4);
                public static final Pose FINAL_TAKE = new Pose(50.7, -87.3, 1.22);

            }

        }
    }







    // BLUEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEe=========================


    public static class Blue {
        public static class Start {
            public static final Pose CLOSE_GATE_FACED = new Pose(37.83, 0.37, 0);
            public static final Pose CLOSE_LEGAL = new Pose(36.96, -0.43, 0);
        }

        public static final Pose SCORE_POSE_GATE_FACED = new Pose(2.8, 40.7, 0);
        public static final Pose SCORE_POSE_GATE_FACED_IN_ZONE = new Pose(2.8,20.7, 0);
        public static final Pose SCORE_POSE_LEAVE = new Pose(0, 35.7, 0);

        public static class Take1 {
            public static final Pose FINAL = new Pose(46, 41.4, 0);
            public static final Pose FINAL_TO_GATE = new Pose(26, 48.4, 0);
        }

        public static class Take2 {
            public static final Pose CURVE_TAKE = new Pose(-25.67, 70.2, 0);
            public static final Pose CURVE_SCORE = new Pose(5.83, 75.2, 0);
            public static final Pose FINAL = new Pose(57, 69, 0);
            public static final Pose START = new Pose(15, 69, 0);
        }

        public static class Take3 {
            public static final Pose FINAL = new Pose(56, 88.4, 0);
            public static final Pose FINAL_CURVE = new Pose(-2, 104.5, 0);
        }

        public static final Pose GATE_OPEN = new Pose(53, 62.6, -0.5);
        public static final Pose GATE_TAKE = new Pose(55,73.4,-1.04);
        public static final Pose GATE_SOSAT = new Pose(55,66.7,-1.04);
        public static final Pose GATE_OPEN_FAR = new Pose(60,58,0);



        public static final Pose GATE_OPEN_FAR_GATE = new Pose(60, 48.38, 0);
        public static final Pose GATE_OPEN_FAR_CURVE = new Pose(42,58,0);

        public static final Pose GATE_GAY = new Pose(48.8,63.95,-0.6);

        public static final Pose TARGET_AFTER_AUTO = new Pose(44.5, 37.42, 0);


        public static final Pose GOAL_POSE = new Pose(58.01, -10.3, 0);


        public static class Long {
            public static final Pose START = new Pose(-2.4, 106.98, 0);
            public static final Pose SCORE_POSE = new Pose(8.76, 110.6, 0);

            public static class Human {
                public static final Pose HUMAN_FINAL = new Pose(53.34, 116.63, 0);
                public static final Pose HUMAN_LEFT = new Pose(48.34, 112, -0.6);
                public static final Pose HUMAN_RIGHT = new Pose(48.34, 119, 0.6);
            }

            public static class Take3 {
                public static final Pose FINAL = new Pose(58, 87, 0);
                public static final Pose FINAL_CURVE = new Pose(0, 80.68, 0);
            }

            public static class Take {
                public static final Pose FINAL = new Pose(51, 115, 0);
                public static final Pose FINAL_TO_TAKE = new Pose(52.04, 112.69, -1.4);
                public static final Pose FINAL_TAKE = new Pose(50.7, 87.3, -1.22);

            }

        }
    }
}