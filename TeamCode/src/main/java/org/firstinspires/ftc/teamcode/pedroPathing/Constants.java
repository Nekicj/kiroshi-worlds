package org.firstinspires.ftc.teamcode.pedroPathing;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.control.FilteredPIDFCoefficients;
import com.pedropathing.control.PredictiveBrakingCoefficients;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.ftc.FollowerBuilder;
import com.pedropathing.ftc.drivetrains.MecanumConstants;
import com.pedropathing.ftc.localization.constants.PinpointConstants;
import com.pedropathing.paths.PathConstraints;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@Configurable
public class Constants {
    public static MecanumConstants driveConstants = new MecanumConstants()
            .leftFrontMotorName("lfd")
            .leftRearMotorName("lbd")
            .rightFrontMotorName("rfd")
            .rightRearMotorName("rbd")
            .leftFrontMotorDirection(DcMotorSimple.Direction.REVERSE)
            .leftRearMotorDirection(DcMotorSimple.Direction.REVERSE)
            .rightFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightRearMotorDirection(DcMotorSimple.Direction.FORWARD)

            .xVelocity(81.90331550658217)
            .yVelocity(61.031297578586376);

    public static FollowerConstants followerConstants = new FollowerConstants()
            .mass(12.65)
            .forwardZeroPowerAcceleration(-35.336271425888235)
            .lateralZeroPowerAcceleration(-72.19544871804803)

            .predictiveBrakingCoefficients(new PredictiveBrakingCoefficients(0.19,0.12273752264165066,0.0020948476866379903

            ))

//            .translationalPIDFCoefficients(new PIDFCoefficients(
//                    0.28,
//                    0,
//                    0.014,
//                    0.016
//            ))
//
//            .translationalPIDFSwitch(9)
//            .secondaryTranslationalPIDFCoefficients(new PIDFCoefficients(
//                    0.06,
//                    0,
//                    0.004,                     //0.004,
//                    0.03                //0.02
//            ))
//            .useSecondaryTranslationalPIDF(true)
//
//            .drivePIDFCoefficients(new FilteredPIDFCoefficients(
//                    0.025,
//                    0,
//                    0.00014,
//                    0.6,
//                    0.02
//            ))
//            .useSecondaryDrivePIDF(true)
//            .secondaryDrivePIDFCoefficients(new FilteredPIDFCoefficients(
//                    0.0042,
//                    0,
//                    0.000002,
//                    0.6,
//                    0.01
//            ))
//
//
//            .useSecondaryHeadingPIDF(true)
//
//            .headingPIDFCoefficients(new PIDFCoefficients(
//                    0.4,
//                    0,
//                    0.001,
//                    0.08
//            ))
//            .secondaryHeadingPIDFCoefficients(new PIDFCoefficients(
//                    1.4, //2.5
//                    0,
//                    0.06,   //0.1
//                    0.0013 //0.0005
//            ))

            .drivePIDFSwitch(20)
            .headingPIDFSwitch(0.07)
            .holdPointHeadingScaling(0.2) //0.2
            .holdPointTranslationalScaling(0.3) //0.3
            .turnHeadingErrorThreshold(0.005)
            .automaticHoldEnd(true);


    public static PinpointConstants localizerConstants = new PinpointConstants()
//            .forwardPodY(-3.21)
//            .strafePodX(-2.98)

            .forwardPodY(-3.14965)
            .strafePodX(-2.911920)

            .hardwareMapName("pinpoint")
//            .yawScalar(1.000477) 0.99747351
//            .yawScalar(0.99747351)

            .encoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD)

            .distanceUnit(DistanceUnit.INCH)


            .forwardEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
            .strafeEncoderDirection(GoBildaPinpointDriver.EncoderDirection.FORWARD);


    public static PathConstraints pathConstraints = new PathConstraints(
            0.995,
            1,
            1,
            1,
            100,
            1,
            10,
            1

    );

    public static Follower createFollower(HardwareMap hardwareMap) {
        return new FollowerBuilder(followerConstants, hardwareMap)

                .mecanumDrivetrain(driveConstants)
                .pinpointLocalizer(localizerConstants)
                .pathConstraints(pathConstraints)
                .build();
    }
}