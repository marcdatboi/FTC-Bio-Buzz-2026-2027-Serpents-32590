



package org.firstinspires.ftc.teamcode.roboticsmain.helpers;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Prism.Color;
import org.firstinspires.ftc.teamcode.Prism.PrismAnimations;
import org.firstinspires.ftc.teamcode.Prism.GoBildaPrismDriver;
import org.firstinspires.ftc.teamcode.roboticsmain.SerpentsRobotHardware;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SerpentsLEDLighting
{
    private final HardwareMap hwMap;
    private GoBildaPrismDriver prism;
    private int ledAmount;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final PrismAnimations.SineWave green = new PrismAnimations.SineWave(
            Color.TRANSPARENT,
            Color.GREEN,
            1000, // in ms
            0.7f,
            1.0f
    );

    public SerpentsLEDLighting(int ledAmount, HardwareMap hwMap) {
        this.hwMap = hwMap;
        this.ledAmount = ledAmount;
    }

    public void init() {
        prism = hwMap.get(GoBildaPrismDriver.class, "prism"); // E3
        prism.clearAllAnimations();

        // Set up solid green from LED 0 to LED 23 (24 LEDs total)
        this.green.setStartIndex(0);
        this.green.setStopIndex(this.ledAmount - 1);
        prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, this.green);
    }
}
