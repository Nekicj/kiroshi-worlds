package org.firstinspires.ftc.teamcode.Controllers;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Components.asmConfig;

@Config
public class Niggantroller {
    private double intakeDirection = 0;
    private IntakeController intakeController;
    private ShooterController shooterController;
    private CommandScheduler outtakeScheduler;
    private StopperController stopperController;

    public Niggantroller(HardwareMap hardwareMap,Telemetry newTelemetry){
        intakeController = new IntakeController();
        shooterController = new ShooterController();
        outtakeScheduler = new CommandScheduler();
        stopperController = new StopperController();

        intakeController.initialize(hardwareMap,"intake1","intake2","leftIntake","rightIntake");
        shooterController.initialize(hardwareMap,"shooter_l","shooter_r","r_angle", ShooterController.servoClose);
        stopperController.initialize(hardwareMap,"stopper",false);
    }

    private boolean isShooting = false;

    public static double shooterSpeed = asmConfig.motorVelocityClose;

    private int intakeState = 0;



    public void update(boolean isBack){
        outtakeScheduler.update();
        shooterController.update();
        intakeController.update();
        if(this.intakeState == -1){
            intakeController.setServosPos(IntakeController.IntakeState.INTAKE);
        }
        else if(this.intakeState == 0){
            intakeController.setServosPos(IntakeController.IntakeState.FOURTH);
        }
        else if(this.intakeState == 1){
            intakeController.setServosPos(IntakeController.IntakeState.INTAKE);
        }
    }



    public void showTelemetry(Telemetry telemetry){
        intakeController.showTelemetry(telemetry);
        telemetry.update();
    }


    public void intakePower(int intakeState){
        intakeController.setIntakePower(intakeState);
    }




    public void intakeEpt(int intakeState){

        if(this.intakeState == intakeState){
            this.intakeState = 0;
        }
        else{
            this.intakeState = intakeState;
        }

        intakeController.setIntakePower(this.intakeState);
//
//        switch ( this.intakeState){
//            case -1:
//                intakeController.setServosPos(IntakeController.IntakeState.INTAKE);
//                intakeController.setIntakePower(this.intakeState);
//            case 0:
//                intakeController.setServosPos(IntakeController.IntakeState.FOURTH);
//                intakeController.setIntakePower(this.intakeState);
//            case 1:
//                intakeController.setServosPos(IntakeController.IntakeState.INTAKE);
//                intakeController.setIntakePower(this.intakeState);
//            case 2:
//                intakeController.setServosPos(IntakeController.IntakeState.GATE);
//                intakeController.setIntakePower(0);
//            case 3:
//                intakeController.setServosPos(IntakeController.IntakeState.GATE);
//                intakeController.setIntakePower(-1);
//        }


    }

    public double getIntakePower(){
        return intakeController.getIntakePower();
    }

    public void setDirectionPos(double pos){
        shooterController.setDirectionPos(pos);
    }

    public void shooterVelocityGraph(PanelsTelemetry dashboard){
        shooterController.sendGraphData(dashboard);
    }

    public double getShooterSpeed(){
        return shooterController.getCurrentVelocity();
    }
    public double getTargetSpeed(){return shooterController.getTargetVelocityRPM();
    }

    public void toShootShooter(boolean isShoot){
        isShooting = isShoot;
        if(isShooting){
            shooterController.setShooterVelocity(shooterSpeed);
        }else{
            shooterController.setShooterVelocity(0);
        }
    }

    public void shootBall(boolean toShoot,double transferSpeed){
        if(toShoot){
            intakeController.setIntakePower(-1 * transferSpeed);
            setStopper(false);
        }else{
            setStopper(true);
        }

    }

    public void shootBall(boolean toShoot){
        shootBall(toShoot,asmConfig.transferSpeed);

    }

    public void setStopper(boolean isStopper){
        stopperController.setStopper(isStopper);
    }

    public void updateShooterForDistance(double distance) {
        shooterController.setParametersForDistance(distance);
    }

    public void showShooterTelemetry(Telemetry telemetry){
        shooterController.showTelemetry(telemetry);
    }

    public boolean checkShooterVelocity(double targetVelocity,double offset){
        return shooterController.checkVelocity(targetVelocity,offset);
    }

    public void setShooterVelocity(double velocity){
        shooterSpeed = velocity;
    }


//    public void toTakeSpecimen(){
//
//        outtakeScheduler.clearQueue();
//        outtakeScheduler.setAutoReset(false);
//
//        outtakeScheduler.scheduleCommand(()->  liftController.setTargetPosition(LiftController.Position.SPECIMEN_TAKE.getPos()));
//        outtakeScheduler.scheduleCommand(outtakeController::setOuttakeToTake);
//        outtakeScheduler.scheduleCommand(outtakeController::setClawRotateToTake);
//        outtakeScheduler.scheduleCommand(outtakeController::setClawOpen);
//
//        outtakeScheduler.start();
//
//    }
}
