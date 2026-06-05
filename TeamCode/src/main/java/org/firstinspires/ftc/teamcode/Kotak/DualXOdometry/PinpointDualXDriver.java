/*
 * PinpointDualXDriver.java
 *
 * Алгоритм правого пода полностью повторяет то, что Pinpoint
 * делает внутри для левого. Два исправления:
 *
 *  1. Компенсация поворота: raw + offset * dH  (НЕ sin!)
 *     Вывод: v = ω×r → v_x = -ω*d → ∫ = -d*dH → corrected = raw + offset*dH
 *
 *  2. Перевод в мировые координаты: dX_world = corrected * cos(heading)
 *     Без этого после любого поворота позиции расходятся.
 *
 * Физическая схема:
 *   ←── LEFT_OFFSET(+) ──→ [ЦЕНТР] ←── RIGHT_OFFSET(-) ──→
 *        [Left X Pod]                      [Right X Pod]
 *       (через Pinpoint)                  (DcMotorEx порт)
 */
package org.firstinspires.ftc.teamcode.Kotak.DualXOdometry;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class PinpointDualXDriver {

    // ── ядро ─────────────────────────────────────────────────────
    private final GoBildaPinpointDriver pinpoint;
    private final DcMotorEx             xEncRight;

    // ── константы ────────────────────────────────────────────────
    private static final float  TICKS_4BAR        = 19.89436789f;
    private static final float  TICKS_SWINGARM    = 13.26291192f;
    private static final double POS_THRESHOLD     = 5000.0;
    private static final double VEL_THRESHOLD     = 10000.0;
    private static final double DIVERGE_THRESHOLD = 20.0;

    // ── настройки правого пода ───────────────────────────────────
    private float   rightTicksPerMm      = TICKS_4BAR;
    private boolean rightReversed        = false;

    /**
     * Боковой офсет правого пода от центра робота в мм.
     * Слева → положительное, справа → отрицательное (как у Pinpoint).
     * Например: -137.74928 если симметричен левому поду.
     */
    private double rightPodLateralOffset = 0.0;

    // ── состояние правого пода ───────────────────────────────────
    private long   lastTicksRight   = 0;
    private double xFromRight       = 0.0;
    private double xFromRightPrev   = 0.0;
    private double velXRight        = 0.0;
    private long   lastUpdateTimeNs = 0;

    // ── фьюжн ────────────────────────────────────────────────────
    private double  xFused           = 0.0;
    private boolean rightFaultActive = false;


    // ─────────────────────────────────────────────────────────────

    public PinpointDualXDriver(HardwareMap hardwareMap,
                               String pinpointName,
                               String rightEncoderName) {
        pinpoint  = hardwareMap.get(GoBildaPinpointDriver.class, pinpointName);

        xEncRight = hardwareMap.get(DcMotorEx.class, rightEncoderName);
        xEncRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        xEncRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        lastUpdateTimeNs = System.nanoTime();
    }


    // ═══════════════════════════════════════════════════════════════
    //  Делегирование к Pinpoint
    // ═══════════════════════════════════════════════════════════════

    public void setOffsets(double x, double y, DistanceUnit u) { pinpoint.setOffsets(x, y, u); }

    public void setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods p) {
        pinpoint.setEncoderResolution(p);
    }
//    public void setEncoderResolution( tpm) { pinpoint.setEncoderResolution(tpm); }

    public void setEncoderDirections(GoBildaPinpointDriver.EncoderDirection x,
                                     GoBildaPinpointDriver.EncoderDirection y) {
        pinpoint.setEncoderDirections(x, y);
    }

    public double getPosX(DistanceUnit u)  { return pinpoint.getPosX(u); }
    public double getPosY(DistanceUnit u)  { return pinpoint.getPosY(u); }
    public double getHeading(AngleUnit u)  { return pinpoint.getHeading(u); }
    public double getVelX(DistanceUnit u)  { return pinpoint.getVelX(u); }
    public double getVelY(DistanceUnit u)  { return pinpoint.getVelY(u); }
    public double getFrequency()           { return pinpoint.getFrequency(); }

    public GoBildaPinpointDriver.DeviceStatus getDeviceStatus() {
        return pinpoint.getDeviceStatus();
    }


    // ═══════════════════════════════════════════════════════════════
    //  Настройка правого пода
    // ═══════════════════════════════════════════════════════════════

    /** Справа от центра → отрицательное число. Например: -137.74928 */
    public void setRightPodOffset(double offsetMm) {
        rightPodLateralOffset = offsetMm;
    }

    public void setRightEncoderDirection(GoBildaPinpointDriver.EncoderDirection dir) {
        rightReversed = (dir == GoBildaPinpointDriver.EncoderDirection.REVERSED);
    }

    public void setRightEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods pods) {
        rightTicksPerMm = (pods == GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD)
                ? TICKS_4BAR : TICKS_SWINGARM;
    }
    public void setRightEncoderResolution(double tpm)              { rightTicksPerMm = (float) tpm; }
    public void setRightEncoderResolution(double tpu, DistanceUnit u) { rightTicksPerMm = (float) u.toMm(tpu); }


    // ═══════════════════════════════════════════════════════════════
    //  Основной цикл
    // ═══════════════════════════════════════════════════════════════

    public void update() {

        // ── Угол ДО и ПОСЛЕ обновления Pinpoint ───────────────────
        double headingBefore = pinpoint.getHeading(AngleUnit.RADIANS);
        pinpoint.update();
        double headingAfter  = pinpoint.getHeading(AngleUnit.RADIANS);

        // Нормализуем на случай перехода через ±π
        double deltaHeading = headingAfter - headingBefore;
        while (deltaHeading >  Math.PI) deltaHeading -= 2 * Math.PI;
        while (deltaHeading < -Math.PI) deltaHeading += 2 * Math.PI;

        // ── Время ─────────────────────────────────────────────────
        long   nowNs = System.nanoTime();
        double dtSec = (nowNs - lastUpdateTimeNs) / 1_000_000_000.0;
        if (dtSec <= 0 || dtSec > 0.5) dtSec = 0.01;
        lastUpdateTimeNs = nowNs;

        // ── Тики → мм (локальная ось робота) ──────────────────────
        long currentTicks = xEncRight.getCurrentPosition();
        long deltaTicks   = currentTicks - lastTicksRight;
        lastTicksRight    = currentTicks;
        if (rightReversed) deltaTicks = -deltaTicks;
        double rawDeltaMm = deltaTicks / (double) rightTicksPerMm;

        // ── ИСПРАВЛЕНИЕ 1: компенсация поворота ───────────────────
        //
        // Скорость точки (0, offset) при угловой скорости ω:
        //   v = ω × r  →  v_x = -ω * offset
        //   ∫ v_x dt   = -offset * dH  (паразитный тик)
        //
        // Для ОБОИХ подов формула одна и та же:
        //   corrected = raw + offset * dH
        //
        // Левый  (offset = +137.74): паразит = -137.74 * dH → добавляем +137.74 * dH
        // Правый (offset = -137.74): паразит = +137.74 * dH → добавляем -137.74 * dH
        //
        // Проверка: поворот на 180° (dH = π), правый под, offset = -137.74928
        //   raw         ≈ +137.74928 * π ≈ +432.7 мм  (тянется вперёд)
        //   corrected   = +432.7 + (-137.74928) * π = +432.7 - 432.7 = 0  ✓
        //
        double correctedLocalMm = rawDeltaMm + rightPodLateralOffset * deltaHeading;

        // ── ИСПРАВЛЕНИЕ 2: локальные → мировые координаты ─────────
        //
        // Pinpoint.getPosX() — мировые координаты (поле).
        // Чтобы сравнивать корректно, делаем то же самое:
        //   dX_world = dX_local * cos(heading)
        //
        // Без этого: после поворота на 180° локальный "вперёд"
        // = мировой "назад" — xFromRight и getPosX() расходятся навсегда.
        //
        double avgHeading  = headingBefore + deltaHeading * 0.5;  // среднее за тик
        double worldDeltaX = correctedLocalMm * Math.cos(avgHeading);

        // ── Накопление ─────────────────────────────────────────────
        double newXRight = xFromRight + worldDeltaX;
        if (!Double.isNaN(newXRight) && Math.abs(worldDeltaX) < POS_THRESHOLD) {
            xFromRightPrev = xFromRight;
            xFromRight     = newXRight;
        }

        // ── Скорость ───────────────────────────────────────────────
        double newVelRight = worldDeltaX / dtSec;
        if (!Double.isNaN(newVelRight) && Math.abs(newVelRight) < VEL_THRESHOLD) {
            velXRight = newVelRight;
        }

        // ── Фьюжн ──────────────────────────────────────────────────
        double xFromPinpoint = pinpoint.getPosX(DistanceUnit.MM);
        double divergence    = Math.abs(xFromPinpoint - xFromRight);
        rightFaultActive     = divergence > DIVERGE_THRESHOLD;

        if (rightFaultActive) {
            // При сбое — плавно смещаемся к более достоверному источнику
            double dPinpoint = Math.abs(xFromPinpoint - xFused);
            double dRight    = Math.abs(xFromRight    - xFused);
            double target    = (dPinpoint <= dRight) ? xFromPinpoint : xFromRight;
            xFused = xFused + (target - xFused) * 0.3;
        } else {
            xFused = (xFromPinpoint + xFromRight) / 2.0;
        }
    }


    // ═══════════════════════════════════════════════════════════════
    //  Геттеры
    // ═══════════════════════════════════════════════════════════════

    /** X из фьюжна двух энкодеров, мировые координаты, мм. */
    public double getFusedX()            { return xFused; }

    /** X только от правого энкодера, мировые координаты, мм. */
    public double getXFromRight()        { return xFromRight; }

    /** Скорость правого энкодера, мировые координаты, мм/сек. */
    public double getVelXRight()         { return velXRight; }

    /** true если правый энкодер сильно расходится с Pinpoint'ом. */
    public boolean isRightEncoderFault() { return rightFaultActive; }

    /** Расхождение между двумя X-подами, мм. */
    public double getDivergenceMm() {
        return Math.abs(pinpoint.getPosX(DistanceUnit.MM) - xFromRight);
    }

    public String getDualXDebug() {
        return String.format(
                "X fused=%.1f  pinpt=%.1f  right=%.1f  div=%.1f mm  %s",
                xFused,
                pinpoint.getPosX(DistanceUnit.MM),
                xFromRight,
                getDivergenceMm(),
                rightFaultActive ? "⚠ FAULT" : "OK"
        );
    }


    // ═══════════════════════════════════════════════════════════════
    //  Сброс
    // ═══════════════════════════════════════════════════════════════

    public void resetPosAndIMU() {
        pinpoint.resetPosAndIMU();
        resetRightEncoder();
    }

    /** Синхронизировать правый энкодер с Pinpoint (после AprilTag коррекции). */
    public void syncRightEncoderToPinpoint() {
        xEncRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        xEncRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        lastTicksRight   = 0;
        xFromRight       = pinpoint.getPosX(DistanceUnit.MM);
        xFused           = pinpoint.getPosX(DistanceUnit.MM);
        rightFaultActive = false;
    }

    private void resetRightEncoder() {
        xEncRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        xEncRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        lastTicksRight   = 0;
        xFromRight       = 0;
        xFromRightPrev   = 0;
        xFused           = 0;
        velXRight        = 0;
        rightFaultActive = false;
        lastUpdateTimeNs = System.nanoTime();
    }
}