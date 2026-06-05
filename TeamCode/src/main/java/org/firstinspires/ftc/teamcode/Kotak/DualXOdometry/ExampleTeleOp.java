/*
 * ExampleTeleOp.java
 *
 * Пример TeleOp с PinpointDualXDriver + управление турелью.
 * Показывает как инициализировать и использовать в loop().
 */

package org.firstinspires.ftc.teamcode.Kotak.DualXOdometry;

import static java.lang.Thread.sleep;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.I2cDeviceSynchSimple;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@TeleOp(name = "TeleOp DualX", group = "0")
public class ExampleTeleOp extends OpMode {

    private PinpointDualXDriver odometry;

    @Override
    public void init() {

        odometry = new PinpointDualXDriver(hardwareMap, "pinpoint", "rfd");

        odometry.setOffsets(137.74928, -12.827, DistanceUnit.MM);
        odometry.setRightPodOffset(-137.74928);                  // правый под: 150мм справа
//        odometry.setRightPodForwardOffset(0.0);

        // 4. Тип подов
        odometry.setEncoderResolution(
                GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        odometry.setRightEncoderResolution(
                GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        odometry.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.REVERSED,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
        odometry.setRightEncoderDirection(
                GoBildaPinpointDriver.EncoderDirection.REVERSED);

        odometry.resetPosAndIMU();

        telemetry.addData("Status", "Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {



        odometry.update();

        double robotX   = odometry.getFusedX();
        double robotY   = odometry.getPosY(DistanceUnit.MM);
        double robotHdg = odometry.getHeading(AngleUnit.RADIANS);


        telemetry.addData("X", robotX);
        telemetry.addData("Y", robotY);
        telemetry.addData("Heading", robotHdg);

        if(gamepad1.aWasPressed()){
            odometry.resetPosAndIMU();
            try {
                sleep(300);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            odometry.syncRightEncoderToPinpoint();
            try {
                sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        }
        ;
        telemetry.addLine(odometry.getDualXDebug());
//        telemetry.addData("Pinpoint status", odometry.getDeviceStatus());
//        telemetry.addData("Pinpoint Hz", odometry.getFrequency());

        if (odometry.isRightEncoderFault()) {
            telemetry.addLine("PISYA");
        }

        telemetry.update();
    }
}
