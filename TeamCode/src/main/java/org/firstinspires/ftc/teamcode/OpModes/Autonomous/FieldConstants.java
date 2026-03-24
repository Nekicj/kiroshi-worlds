package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.geometry.Pose;

@Config
public class FieldConstants {

    public static class Red {
        public static class Start {
            public static final Pose CLOSE = new Pose(-5.93,-11.2,0);
            public static final Pose CLOSE_GATE_FACED = new Pose(34.7,0.9,0);
            public static final Pose FAR = new Pose(0,0,0);
        }

        public static final Pose SCORE_POSE = new Pose(43.41, 17, 0);
        public static final Pose SCORE_POSE_GATE_FACED = new Pose(5.83, -43.7, 0);
//        public static final Pose SCORE_POSE_GATE_FACED = new Pose(1.83, -38.7, 0);

        public static class Take1 {
//            public static final Pose START = new Pose(40, 4.93, 1.57);
            public static final Pose FINAL = new Pose(46.5, -38.17, 0);
        }

        public static class Take2 {
            public static final Pose START = new Pose(9.74, -66.7, 0);
            public static final Pose CURVE_TAKE = new Pose(-45.67,-72.2,0);
            public static final Pose CURVE_SCORE = new Pose(5.83,-72.2,0);
//            public static final Pose START_CURVE = new Pose(15, -72, 0);
            public static final Pose FINAL = new Pose(52, -67.67676767, 0);
//            public static final Pose FINAL_CURVE = new Pose(62, -70, 0);
        }

        public static class Take3 {
            public static final Pose START = new Pose(12, -90, 0);
            public static final Pose START_CURVE = new Pose(18, -96, 0);
            public static final Pose FINAL = new Pose(54, -90, 0);
            public static final Pose FINAL_CURVE = new Pose(0, -101, 0);
        }

        public static final Pose GATE_OPEN = new Pose(51.5, -61.6, 0.55);
//        public static final Pose GATE_TAKE_CURVE = new Pose(80,17.3,1.57);
        public static final Pose GATE_TAKE = new Pose(52,-72.4,1.04);
        public static final Pose GATE_SOSAT = new Pose(51.5,-67.9,0.4);
//        public static final Pose GATE_TAKE_CURVA = new Pose( 67,32.5,2.548);

//        public static final Pose GATE_GNDON = new Pose(66.7,28.8,2.10);

        public static final Pose GATE_1 = new Pose(66,23,1.57);
        public static final Pose GOAL_POSE = new Pose(35,10,0);



        public static class Long{
            public static final Pose START_POSE = new Pose(0.95,0.67,-1.57);
            public static final Pose SCORE_POSE = new Pose(-5.28,6.59,-1.57);



            public static class Take3{
                public static final Pose START = new Pose(19.43,-15.65,-1.57);
                public static final Pose FINAL = new Pose(19.43,-40,-1.57);

                public static final Pose START_CURVE = new Pose(22.83,-12.65,-1.57);
                public static final Pose FINAL_CURVE = new Pose(22.83,-40,-1.57);
            }

            public static class TakeHuman {
                public static final Pose START = new Pose(-7.4,-30,-1.57);
                public static final Pose FINAL = new Pose(-7.4,-43,-1.57);
            }

            public static class TakeGate{
                public static final Pose START = new Pose(-3.56,-40.70,-0.6);
                public static final Pose FINAL = new Pose(20.56,-40.70,-0.6);
            }

            public static final Pose GOAL_POSE = new Pose(118,-43.3,0);
        }
    }







    // BLUEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEe=========================


    public static class Blue {
        public static class Start {
            public static final Pose CLOSE = new Pose(-5.93,-11.2,0);
            public static final Pose CLOSE_GATE_FACED = new Pose(0.777,-10.406,-1.57);
            public static final Pose FAR = new Pose(0,0,0);
        }

        public static final Pose SCORE_POSE = new Pose(43.41, 17, 0);
        public static final Pose SCORE_POSE_GATE_FACED = new Pose(43.41, 17, -1.57);

        public static class Take1 {
            public static final Pose START = new Pose(40, -4.93, -1.57);
            public static final Pose FINAL = new Pose(43.41, -28.2, -1.57);
        }

        public static class Take2 {
            public static final Pose START = new Pose(66.9, 17, -1.57);
            public static final Pose START_CURVE = new Pose(70.9, 17, -1.57);
            public static final Pose FINAL = new Pose(66, -37, -1.57);
            public static final Pose FINAL_CURVE = new Pose(70, -57, -1.57);
        }

        public static class Take3 {
            public static final Pose START = new Pose(91.5, 19.465, -1.57);
            public static final Pose START_CURVE = new Pose(96, 19.465, -1.57);
            public static final Pose FINAL = new Pose(91.5, -32, -1.57);
            public static final Pose FINAL_CURVE = new Pose(96, -43, -1.57);
        }

        public static final Pose GATE_OPEN = new Pose(63, -27.5, -1.57);
        public static final Pose GATE_TAKE_CURVE = new Pose(80,-17.3,-1.57);
        public static final Pose GATE_TAKE = new Pose(70.5,-32.5,-2.548);
        public static final Pose GATE_TAKE_CURVA = new Pose(63,-32.5,-2.548);

        public static final Pose GATE_GNDON = new Pose(66.7,-28.8,-2.10);

        public static final Pose GOAL_POSE = new Pose(-8,-32,0);


        public static final Pose GATE_POOPER = new Pose(67.7,-27.11,-2.26);


        public static class Long{
            public static final Pose START_POSE = new Pose(0.95,-0.67,1.57);
            public static final Pose SCORE_POSE = new Pose(-5.28,-6.59,1.57);



            public static class Take3{
                public static final Pose START = new Pose(19.43,15.65,1.57);
                public static final Pose FINAL = new Pose(19.43,40,1.57);

                public static final Pose START_CURVE = new Pose(22.83,12.65,1.57);
                public static final Pose FINAL_CURVE = new Pose(22.83,40,1.57);
            }

            public static class TakeHuman {
                public static final Pose START = new Pose(-7.4,30,1.57);
                public static final Pose FINAL = new Pose(-7.4,43,1.57);
            }

            public static class TakeGate{
                public static final Pose START = new Pose(-3.56,40.70,0.6);
                public static final Pose FINAL = new Pose(20.56,40.70,0.6);
            }

            public static final Pose GOAL_POSE = new Pose(118,43.3,0);
        }
    }
}