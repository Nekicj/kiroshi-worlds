/**
 * @author Nekicj - 27674 Always Kiroshi
 */

package org.firstinspires.ftc.teamcode.OpModes.TeleOp;

import static java.lang.Thread.sleep;

import android.annotation.SuppressLint;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.geometry.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Controllers.Niggantroller;
import org.firstinspires.ftc.teamcode.Controllers.RobotController;
import org.firstinspires.ftc.teamcode.Controllers.ShooterControllerPIDVSA;
import org.firstinspires.ftc.teamcode.Controllers.TurretControllers.AsmitSuri;
import org.firstinspires.ftc.teamcode.Controllers.TurretControllers.AsmitSuriPisya;
import org.firstinspires.ftc.teamcode.Utils.Components.asmConfig;
import org.firstinspires.ftc.teamcode.Utils.Components.asmGamepadEx;
import org.firstinspires.ftc.teamcode.Utils.Components.asmServoEx;

import java.util.List;


// Давид ебаный гондон, Сосал?// оес
@Config
@TeleOp(name = "RamazanGandon", group = "1")
public class testOp extends OpMode {
    private Niggantroller niggantroller;
    private RobotController condomtroller;
    private asmGamepadEx chlenoVod;
    private AsmitSuriPisya turretController;
    private asmServoEx led = null;

    private double targetVelocityToCheck = asmConfig.motorVelocityClose;
    private double offset = asmConfig.motorOffsetClose;
    private boolean isCloseScore = true;
    private boolean elixir = false;
    private boolean isTurretFieldAngle = false;
    public static boolean isTurretReset = false;
    private boolean isRobotCentric = false;
    private boolean isBlue = false;
    private boolean isTurret = false;
    private boolean isShooting = false;

    private static final double MAX_ACCEL = 8.0;
    private static final double MAX_DECEL = 3.0;

    private double filteredForward = 0;
    private double filteredStrafe = 0;
    private double filteredRotate = 0;
    private long lastRampTime = 0;

    private ElapsedTime loopTimer = new ElapsedTime();
    private ElapsedTime ledTimer = new ElapsedTime();
    private ElapsedTime telemetryTimer = new ElapsedTime();
    private ElapsedTime stopperShootingTimer = new ElapsedTime();
    private int loopCounter = 0;
    private double currentHz = 0;
    private double avgLoopTime = 0;

    private double forward, strafe, rotate;

    public static boolean enableSpeedCompensation = true;
    public static double turretLookahead = 0.1;
    public static double turretAngularComp = 0.7;
    public static double turretLinearComp = 1.5;
    public static double maxLoopHz = 70.0;
    public static boolean isTelemetry = false;

    public static Pose robotPose = new Pose(0,0,0);
    public static Pose resetPose = new Pose(0,0,0);
    public static boolean isAutos = false;

    private int counter = 0;
    private List<LynxModule> hubs;


    @Override
    public void init_loop() {
        condomtroller.setPose(robotPose);
    }

    @Override
    public void init() {
        hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        isBlue = asmConfig.isBlue;
        if(isBlue){
            resetPose = new Pose(asmConfig.targetResetBlueAuto.getX(),asmConfig.targetResetBlueAuto.getY(),0);
        }else{
            resetPose = new Pose(asmConfig.targetResetRedAuto.getX(),asmConfig.targetResetRedAuto.getY(),0);
        }


        if (!isTelemetry) {
            telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        }

        chlenoVod = new asmGamepadEx(gamepad1);
        niggantroller = new Niggantroller(hardwareMap, telemetry);

        condomtroller = new RobotController();
        condomtroller.initialize(hardwareMap, true);
        condomtroller.resetHeading();
        condomtroller.setPose(robotPose);

        turretController = new AsmitSuriPisya();
        turretController.initialize(hardwareMap,"leftTurret","rightTurret");

        if (enableSpeedCompensation) {
            AsmitSuri.predictionTime = turretLookahead;
            AsmitSuri.angularCompensationGain = turretAngularComp;
            AsmitSuri.linearCompensationGain = turretLinearComp;
        }

        turretController.setTurretMode(AsmitSuriPisya.TurretMode.FIELD_ANGLE);

        if (isBlue) {
            turretController.setFieldAngleTarget(asmConfig.targetTurretCloseFieldCentricBlue);
            turretController.setTargetPoint(asmConfig.targetGoalBlueAuto.getX(), asmConfig.targetGoalBlueAuto.getY());
        } else {
            turretController.setFieldAngleTarget(asmConfig.targetTurretCloseFieldCentric);
            turretController.setTargetPoint(asmConfig.targetGoalRedAuto.getX(), asmConfig.targetGoalRedAuto.getY());
        }

        ledTimer.reset();
        loopTimer.reset();
        telemetryTimer.reset();
        stopperShootingTimer.reset();

        led = new asmServoEx(hardwareMap.get(Servo.class,"led"));
        led.setPwmRange(500,2500);


        telemetry.addData("isAutos: ", isAutos);
        telemetry.addData("robotPose: ", robotPose);
        telemetry.addData("isBlue: ", isBlue);
        telemetry.update();
    }

    @Override
    public void loop() {
        for (LynxModule hub : hubs) {
            hub.clearBulkCache();
        }
        long startTime = System.nanoTime();
        updateTelemetry();
        loopCounter++;
        chlenoVod.update();

        forward = -gamepad1.left_stick_y;
        strafe = -gamepad1.left_stick_x;
        rotate = -gamepad1.right_stick_x;

        if (forward > 0.4 && !isTurret) {
            isTurret = true;
        }
        forward = (Math.abs(forward) < 0.05) ? 0 : forward;
        strafe = (Math.abs(strafe) < 0.05) ? 0 : strafe;
        rotate = (Math.abs(rotate) < 0.1) ? 0 : rotate;

        rampInputs();
        try {
            buttons();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        updateTurret();
        controlShooting();
        updateLed();

        turretController.setVelocities(condomtroller.getVelX(), condomtroller.getVelY(), condomtroller.getAngularVelY());
        if(isTurret){
            turretController.update(new Pose(condomtroller.getPosX(), condomtroller.getPosY(), condomtroller.getHeading()),elixir);

            if (turretController.getCurrentMode() == AsmitSuriPisya.TurretMode.MOVING_SHOT) {
                if(!elixir){
                    niggantroller.toShootShooter(false);
                }else{
                    double futureDist = turretController.getFutureDistance();
                    niggantroller.updateShooterForDistance(futureDist);
                }

            }
        }


        niggantroller.update(gamepad2.back);



        long endTime = System.nanoTime();
        double loopTimeMs = (endTime - startTime) / 1_000_000.0;
        avgLoopTime = (avgLoopTime * 0.9) + (loopTimeMs * 0.1);
        currentHz = 1000.0 / avgLoopTime;

        if (telemetryTimer.milliseconds() > 100) {
            telemetryTimer.reset();
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private void buttons() throws InterruptedException {
        if (chlenoVod.isXPressed()) elixir = !elixir;
        if (chlenoVod.isAPressed()) isTurretFieldAngle = !isTurretFieldAngle;
        if (chlenoVod.isYPressed()) isRobotCentric = !isRobotCentric;

        if (gamepad1.backWasPressed()) {
            condomtroller.resetHeading();
            sleep(500);
            setRobotPoseReset();
            gamepad1.rumble(0.1, 0.1, 200);
        }


            if (chlenoVod.isRightBumperPressed()) {
                niggantroller.intakeEpt(-1);
                niggantroller.shootBall(false);
            } else if (chlenoVod.isLeftBumperPressed()) {
                niggantroller.intakeEpt(1);
            }

            if (chlenoVod.isRightTriggerPressed(0.15) && elixir) {
                isShooting = true;
                stopperShootingTimer.reset();
                niggantroller.intakeEpt(0);
//                niggantroller.shootBall(true);
            }

            if(isShooting && stopperShootingTimer.milliseconds() < 100){
                niggantroller.setStopper(false);
            }else if(isShooting && stopperShootingTimer.milliseconds() > 100){
                stopperShootingTimer.reset();
                isShooting = false;
                niggantroller.shootBall(true);
            }

            if (chlenoVod.isRightStickButtonPressed()) {
                isCloseScore = true;
            } else if (chlenoVod.isLeftStickButtonPressed()) {
                isCloseScore = false;
            }

            if (gamepad1.touchpadWasPressed()) {
                condomtroller.resetHeading();
                sleep(500);
                gamepad1.rumble(0.1, 0.1, 200);
            setRobotPoseAfterAuto();
                sleep(200);
                gamepad1.rumble(0.5, 0.5, 200);
            }
        }
    public void setRobotPoseAfterAuto(){
        condomtroller.setPose(robotPose);
    }

    public void setRobotPoseReset(){
        condomtroller.setPose(resetPose);
    }

    private void updateLed(){
        if(niggantroller.getIntakePower() == 0 && !elixir){
            led.setPosition(0.538);
        }
        else if(niggantroller.getIntakePower() == -1 && !elixir){
            led.setPosition(0.698);
        }else if(niggantroller.getIntakePower() == 0 && elixir){
            led.setPosition(0.303);
        }else if(niggantroller.getIntakePower() == -1 && elixir){

            if (ledTimer.milliseconds() > 700) {
                ledTimer.reset();
                led.setPosition(0.698);
            }else{
                led.setPosition(0.303);
            }



        }
    }

    private void rampInputs() {
        long now = System.nanoTime();
        double dt = (now - lastRampTime) * 1e-9;
        if (dt <= 0 || dt > 0.05) {
            lastRampTime = now;
            filteredForward = forward;
            filteredStrafe = strafe;
            filteredRotate = rotate;
            condomtroller.update(filteredStrafe, -filteredForward, filteredRotate, 0.65, false, isRobotCentric);
            return;
        }
        lastRampTime = now;

        filteredForward = forward;
        filteredStrafe = strafe;
        filteredRotate = rotate;

        condomtroller.update(filteredStrafe, -filteredForward, filteredRotate, 0.65, false, isRobotCentric);
    }


    private void updateTurret() {
            if (isTurretFieldAngle) {
                turretController.setTurretMode(AsmitSuriPisya.TurretMode.FIELD_ANGLE);
            } else {
                turretController.setTurretMode(AsmitSuriPisya.TurretMode.MOVING_SHOT);
            }
            if(turretController.getCurrentMode() != AsmitSuriPisya.TurretMode.MOVING_SHOT){
                if (isCloseScore) {
                    niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoClose);
                    turretController.setFieldAngleTarget(isBlue ?
                            asmConfig.targetTurretCloseFieldCentricBlue :
                            asmConfig.targetTurretCloseFieldCentric);
                    targetVelocityToCheck = asmConfig.motorVelocityClose;
                    offset = asmConfig.motorOffsetClose;
                    niggantroller.setShooterVelocity(targetVelocityToCheck);

                } else {
                    niggantroller.setDirectionPos(ShooterControllerPIDVSA.servoLong);
                    turretController.setFieldAngleTarget(isBlue ?
                            asmConfig.targetTurretLongFieldCentricBlue :
                            asmConfig.targetTurretLongFieldCentric);
                    targetVelocityToCheck = asmConfig.motorVelocityLong;
                    offset = asmConfig.motorOffsetLong;
                    niggantroller.setShooterVelocity(targetVelocityToCheck);
                }
            }
    }

        private void controlShooting () {
            if (elixir) {
                niggantroller.toShootShooter(true);
            } else {
                niggantroller.toShootShooter(false);
            }
            if (niggantroller.checkShooterVelocity(targetVelocityToCheck, offset)) {
                gamepad1.rumble(0.3, 0.3, 50);
            }
        }
        private void updateTelemetry () {
            telemetry.clear();

            telemetry.addData("Loop Hz", currentHz);
            telemetry.addData("Loop Time", avgLoopTime);
            telemetry.addData("Target Hz", maxLoopHz);
            telemetry.addData("Loops", loopCounter);
            telemetry.addData("reset", isTurretReset);



            if (!isTelemetry) {

                niggantroller.showShooterTelemetry(telemetry);
                niggantroller.shooterVelocityGraph(PanelsTelemetry.INSTANCE);;
                condomtroller.showTelemetry(telemetry);
                telemetry.addData("distanceToTarget",turretController.getFutureDistance());
//            niggantroller.showTelemetry(telemetry);
//            turretController.showTelemetry(telemetry);




                telemetry.addData("shot mode is", isCloseScore ? "closeScore" : "longScore");
                telemetry.addData("turret mode is", isTurretFieldAngle ? "field angle" : "goal orientation");
                telemetry.addData("shooting is", elixir ? "on" : "off");
                telemetry.addData("movement is", isRobotCentric ? "robotCentric" : "fieldCentric");
                telemetry.addData("counter: ",counter);

                telemetry.addData("sticks", String.format("F:%.2f S:%.2f R:%.2f", forward, strafe, rotate));
            }

            telemetry.update();

        }
    }