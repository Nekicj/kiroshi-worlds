///**
// * @author Nekicj - 27674 Always Kiroshi
// */
//
//package org.firstinspires.ftc.teamcode.OpModes.TeleOp;
//
//import static java.lang.Thread.sleep;
//
//import com.acmerobotics.dashboard.FtcDashboard;
//import com.acmerobotics.dashboard.config.Config;
//import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
//import com.pedropathing.geometry.Pose;
//import com.qualcomm.hardware.lynx.LynxModule;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//import org.firstinspires.ftc.teamcode.Controllers.Niggantroller;
//import org.firstinspires.ftc.teamcode.Controllers.RobotController;
//import org.firstinspires.ftc.teamcode.Controllers.ShooterControllerPIDVSA;
//import org.firstinspires.ftc.teamcode.Controllers.TurretControllers.AsmitSuri;
//import org.firstinspires.ftc.teamcode.Utils.amConfig;
//import org.firstinspires.ftc.teamcode.Utils.Components.asmGamepadEx;
//
//import java.util.List;
//
//@Config
//@TeleOp(name = "ラマザン・ゲイ(KIROSHI)", group = "1")
//public class hzOp extends OpMode {
//    private Niggantroller niggantroller;
//    private RobotController condomtroller;
//    private asmGamepadEx chlenoVod;
//    private AsmitSuri turretController;
//
//    private double targetVelocityToCheck = amConfig.motorVelocityClose;
//    private double offset = amConfig.motorOffsetClose;
//    private boolean isCloseScore = true;
//    private boolean elixir = false;
//    private boolean isTurretFieldAngle = true;
//    private boolean isTurretEnabled = false;
//    public static boolean isTurretReset = false;
//    private boolean isRobotCentric = false;
//    private boolean isBlue = false;
//    private boolean isRamp = false;
//    private boolean isTurret = false;
//
//    private ElapsedTime loopTimer = new ElapsedTime();
//    private ElapsedTime ledTimer = new ElapsedTime();
//    private ElapsedTime telemetryTimer = new ElapsedTime();
//    private int loopCounter = 0;
//    private double currentHz = 0;
//    private double avgLoopTime = 0;
//    private double headingAngular = -1.57;
//    private boolean blueLed = false;
//
//    private double forward, strafe, rotate;
//
//    public static boolean enableSpeedCompensation = true;
//    public static double turretLookahead = 0.1;
//    public static double turretAngularComp = 0.7;
//    public static double turretLinearComp = 1.5;
//    public static double maxLoopHz = 60.0;
//    public static boolean isTelemetry = true;
//
//    public static Pose robotPose = new Pose(0,0,0);
//    public static boolean isAutos = false;
//
//    @Override
//    public void init_loop(){
//        condomtroller.setPose(robotPose);
//    }
//
//    @Override
//    public void init() {
//        List<LynxModule> hubs = hardwareMap.getAll(LynxModule.class);
//        for (LynxModule hub : hubs) {
//            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
//        }
//
//        isBlue = amConfig.isBlue;
//
//        if (!isTelemetry) {
//            telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
//        }
//
//        chlenoVod = new asmGamepadEx(gamepad1);
//        niggantroller = new Niggantroller(hardwareMap, telemetry);
//
//        condomtroller = new RobotController();
//        condomtroller.initialize(hardwareMap, true);
////        robotController.resetHeading();
//
//        if (!isAutos) {
//            if (isBlue){
//                robotPose = new Pose(0, 0, Math.toRadians(-90));
//            } else {
//                robotPose = new Pose(0, 0, Math.toRadians(90));
//            }
//        }
//        condomtroller.setPose(robotPose);
//
//        turretController = new AsmitSuri();
//        turretController.initializeWithHeadingController(
//                hardwareMap,
//                "turret",
//                "limelight"
//        );
//
//        if (enableSpeedCompensation) {
//            AsmitSuri.predictionTime = turretLookahead;
//            AsmitSuri.angularCompensationGain = turretAngularComp;
//            AsmitSuri.linearCompensationGain = turretLinearComp;
//        }
//
//        turretController.setTurretMode(AsmitSuri.TurretMode.FIELD_ANGLE);
//        turretController.enableLimelightCorrection(false);
//
//        if (isBlue) {
//            headingAngular =1.57;
//            turretController.setFieldAngleTargetAngular(amConfig.targetTurretCloseFieldCentricBlue,headingAngular);
//            turretController.setTargetPoint(amConfig.targetGoalBlueAuto.getX(), amConfig.targetGoalBlueAuto.getY());
//        } else {
//            headingAngular = -1.57;
//            turretController.setFieldAngleTargetAngular(amConfig.targetTurretCloseFieldCentric,headingAngular);
//            turretController.setTargetPoint(amConfig.targetGoalRedAuto.getX(), amConfig.targetGoalRedAuto.getY());
//        }
//
//        ledTimer.reset();
//        loopTimer.reset();
//        telemetryTimer.reset();
//
//        telemetry.addData("isAutos: ",isAutos);
//        telemetry.addData("robotPose: ",robotPose);
//        telemetry.addData("isBlue: ",isBlue);
//        telemetry.update();
//    }
//
////    @Override
////    public void init_loop() {
//////        robotController.resetHeading();
////        if (gamepad1.y) {
////            robotController.resetPinpoint();
////
////        }
////    }
//
//    @Override
//    public void loop() {
//        long startTime = System.nanoTime();
//        loopCounter++;
//        chlenoVod.update();
//
//        forward = -gamepad1.left_stick_y;
//        strafe = -gamepad1.left_stick_x;
//        rotate = -gamepad1.right_stick_x;
//
//        if(forward > 0.4 && !isTurret){isTurret = true;}
//        forward = (Math.abs(forward) < 0.05) ? 0 : forward;
//        strafe = (Math.abs(strafe) < 0.05) ? 0 : strafe;
//        rotate = (Math.abs(rotate) < 0.1) ? 0 : rotate;
//
//        condomtroller.update(strafe, -forward, rotate, 0.65, false, isRobotCentric,headingAngular);
//        try {
//            buttons();
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//        updateTurret();
//        controlShooting();
//
//        turretController.setVelocities(condomtroller.getVelX(), condomtroller.getVelY(), condomtroller.getAngularVelY());
//        if(isTurret){turretController.update(new Pose(condomtroller.getPosX(), condomtroller.getPosY(), condomtroller.getHeading()));}
//
//
//        niggantroller.update(gamepad2.back);
//
//        if (ledTimer.milliseconds() > 300) {
//            mokirino();
//            ledTimer.reset();
//        }
//
//        long endTime = System.nanoTime();
//        double loopTimeMs = (endTime - startTime) / 1_000_000.0;
//        avgLoopTime = (avgLoopTime * 0.9) + (loopTimeMs * 0.1);
//        currentHz = 1000.0 / avgLoopTime;
//
//        if (telemetryTimer.milliseconds() > 100) {
//            updateTelemetry();
//            telemetryTimer.reset();
//        }
//    }
//
//    private void buttons() throws InterruptedException {
//        if (chlenoVod.isXPressed()) elixir = !elixir;
//        if (chlenoVod.isAPressed()) isTurretFieldAngle = !isTurretFieldAngle;
//        if (chlenoVod.isDpadUpPressed()) isTurretEnabled = !isTurretEnabled;
//        if (chlenoVod.isYPressed()) isRobotCentric = !isRobotCentric;
//        if (chlenoVod.isLeftTriggerPressed(0.2)) {
//            turretController.startCalibration(AsmitSuri.MIN_TURRET_ANGLE);}
//
//
//        if (chlenoVod.isRightBumperPressed()) {
//            niggantroller.intakeEpt(-1);
//            niggantroller.shootBall(false);
//        } else if (chlenoVod.isLeftBumperPressed()) {
//            niggantroller.intakeEpt(1);
//        }
//
//        if (chlenoVod.isRightTriggerPressed(0.15) && elixir) {
//            niggantroller.shootBall(true);
//        }
//
//        if (chlenoVod.isRightStickButtonPressed()) {
//            isCloseScore = true;
//        } else if (chlenoVod.isLeftStickButtonPressed()) {
//            isCloseScore = false;
//        }
//
//        if (chlenoVod.isBPressed()) {
//            isRamp = !isRamp;
//            niggantroller.setRamp(isRamp);
//        }
//
//
//        if (chlenoVod.isDpadDownPressed()) {
//            if(isBlue){
//                if(isCloseScore){turretController.setTargetPoint(amConfig.targetGoalXBlueClose, amConfig.targetGoalYBlueClose);}
//                else{turretController.setTargetPoint(amConfig.targetGoalXBlueLong, amConfig.targetGoalYBlueLong);}
//            }else{
//                if(isCloseScore){turretController.setTargetPoint(amConfig.targetGoalXRedClose, amConfig.targetGoalYRedClose);
//                }else{turretController.setTargetPoint(amConfig.targetGoalXRedLong, amConfig.targetGoalYRedLong);}}
//            if(isBlue){
//                robotPose = new Pose(0,0,Math.toRadians(-90));
//            }else{
//                robotPose = new Pose(0,0,Math.toRadians(90));
//            }
//
//            condomtroller.setPose(robotPose);
//
//            sleep(200);
//            gamepad1.rumble(0.5,0.5,100);
////            robotController.resetHeading();
//
//        }
//
//        if(gamepad1.touchpadWasPressed()){
//            condomtroller.resetHeading();
//            sleep(500);
//            gamepad1.rumble(0.1,0.1,200);
//            setRobotPoseAfterAuto();
//            sleep(200);
//            gamepad1.rumble(0.5,0.5,200);
//        }
//    }
//
//    public void setRobotPoseAfterAuto(){
//        if(isAutos){
//            if(isBlue){turretController.setTargetPoint(amConfig.targetGoalBlueAuto.getX(),amConfig.targetGoalBlueAuto.getY());
//            }else{turretController.setTargetPoint(amConfig.targetGoalRedAuto.getX(),amConfig.targetGoalRedAuto.getY());}
//        }else{
//            if(isBlue){
//                if(isCloseScore){turretController.setTargetPoint(amConfig.targetGoalXBlueClose, amConfig.targetGoalYBlueClose);}
//                else{turretController.setTargetPoint(amConfig.targetGoalXBlueLong, amConfig.targetGoalYBlueLong);}
//            }else{
//                if(isCloseScore){turretController.setTargetPoint(amConfig.targetGoalXRedClose, amConfig.targetGoalYRedClose);
//                }else{turretController.setTargetPoint(amConfig.targetGoalXRedLong, amConfig.targetGoalYRedLong);}
//            }
//        }
////            robotController.resetHeading();
////            sleep(1400);
//        condomtroller.setPose(robotPose);
//    }
//
//    private void updateTurret() {
//        if (isTurretEnabled) {
//            if (turretController.getCurrentMode() != AsmitSuri.TurretMode.CALIBRATING) {
//                if (isTurretFieldAngle) {
//                    turretController.setTurretMode(AsmitSuri.TurretMode.FIELD_ANGLE);
//                } else {
//                    turretController.setTurretMode(AsmitSuri.TurretMode.MOVING_SHOT);
//                }
//
//                if (isCloseScore) {
//                    if (condomtroller.getDistanceTo(turretController.getTargetPose()) < amConfig.distanceToVeryClose && !isTurretFieldAngle) {
//                        niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoVeryClose);
//                        turretController.setFieldAngleTargetAngular(isBlue ?
//                                amConfig.targetTurretCloseFieldCentricBlue :
//                                amConfig.targetTurretCloseFieldCentric, headingAngular);
//                        targetVelocityToCheck = amConfig.motorVelocityVeryClose;
//                        offset = amConfig.MotorOffsetVeryClose;
//                        niggantroller.setShooterVelocity(targetVelocityToCheck);
//                    } else {
//                        niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoClose);
//                        turretController.setFieldAngleTargetAngular(isBlue ?
//                                amConfig.targetTurretCloseFieldCentricBlue :
//                                amConfig.targetTurretCloseFieldCentric, headingAngular);
//                        targetVelocityToCheck = amConfig.motorVelocityClose;
//                        offset = amConfig.motorOffsetClose;
//                        niggantroller.setShooterVelocity(targetVelocityToCheck);
//                    }
//                } else {
//                    niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoLong);
//                    turretController.setFieldAngleTargetAngular(isBlue ?
//                            amConfig.targetTurretLongFieldCentricBlue :
//                            amConfig.targetTurretLongFieldCentric, headingAngular);
//                    targetVelocityToCheck = amConfig.motorVelocityLong;
//                    offset = amConfig.motorOffsetLong;
//                    niggantroller.setShooterVelocity(targetVelocityToCheck);
//                }
//            }
//        } else {
//            if (turretController.getCurrentMode() != AsmitSuri.TurretMode.CALIBRATING) {
//                turretController.setTurretMode(AsmitSuri.TurretMode.ROBOT_RELATIVE);
//                turretController.setTargetAngle(0);
//            }
//        }
//    }
//
//    private void controlShooting() {
//        if (elixir) {
//            niggantroller.toShootShooter(true);
//        } else {
//            niggantroller.toShootShooter(false);}
//        if (niggantroller.checkShooterVelocity(targetVelocityToCheck,offset)) {
//            gamepad1.rumble(0.3, 0.3, 50);}
//    }
//
//    private void mokirino() {
//        blueLed = !blueLed;
//        if (blueLed) {
//            gamepad1.setLedColor(1, 1, 0, 300);
//            gamepad2.setLedColor(0, 0, 1, 300);
//        } else {
//            gamepad1.setLedColor(0, 0, 1, 300);
//            gamepad2.setLedColor(1, 1, 0, 300);
//        }
//    }
//    private void updateTelemetry() {
//        telemetry.clear();
//
//        telemetry.addData("Loop Hz", currentHz);
//        telemetry.addData("Loop Time", avgLoopTime);
//        telemetry.addData("Target Hz", maxLoopHz);
//        telemetry.addData("Loops", loopCounter);
//        telemetry.addData("reset",isTurretReset);
//
//
//
//        if (!isTelemetry) {
//            condomtroller.showTelemetry(telemetry);
//            turretController.showTelemetry(telemetry);
//
//            niggantroller.showShooterTelemetry(telemetry);
//
//            telemetry.addData("shot mode is", isCloseScore ? "closeScore" : "longScore");
//            telemetry.addData("turret is", isTurretEnabled ? "enabled" : "disabled");
//            telemetry.addData("turret mode is", isTurretFieldAngle ? "field angle" : "goal orientation");
//            telemetry.addData("shooting is", elixir ? "on" : "off");
//            telemetry.addData("movement is", isRobotCentric ? "robotCentric" : "fieldCentric");
//            telemetry.addData("distanceToGoal", condomtroller.getDistanceTo(turretController.getTargetPose()));
//
//            telemetry.addData("sticks", String.format("F:%.2f S:%.2f R:%.2f", forward, strafe, rotate));
//        }
//
//        telemetry.update();
//    }
//}