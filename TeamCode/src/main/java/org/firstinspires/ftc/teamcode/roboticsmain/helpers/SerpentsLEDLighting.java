



package org.firstinspires.ftc.teamcode.roboticsmain.helpers;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Prism.Color;
import org.firstinspires.ftc.teamcode.Prism.PrismAnimations;
import org.firstinspires.ftc.teamcode.Prism.GoBildaPrismDriver;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class SerpentsLEDLighting
{
    private final HardwareMap hwMap;
    private GoBildaPrismDriver prism;
    private int ledAmount;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final PrismAnimations.SineWave sineWaveGreen = new PrismAnimations.SineWave(
            Color.TRANSPARENT,
            Color.GREEN,
            1000, // in ms
            0.7f,
            1.0f
    );

    private final PrismAnimations.Solid solidGreen = new PrismAnimations.Solid(Color.GREEN);
    private final PrismAnimations.Blink blinkingGreen = new PrismAnimations.Blink(Color.GREEN, Color.TRANSPARENT);


    public SerpentsLEDLighting(int ledAmount, HardwareMap hwMap) {
        this.hwMap = hwMap;
        this.ledAmount = ledAmount;
    }

    public void init() {
        prism = hwMap.get(GoBildaPrismDriver.class, "prism"); // E3
        prism.clearAllAnimations();

        // Set up types of green starting from LED 0 to LED 23 (24 LEDs total)
        this.sineWaveGreen.setStartIndex(0);
        this.sineWaveGreen.setStopIndex(this.ledAmount - 1);

        this.solidGreen.setStartIndex(0);
        this.solidGreen.setStopIndex(this.ledAmount - 1);

        this.blinkingGreen.setStartIndex(0);
        this.blinkingGreen.setStopIndex(this.ledAmount - 1);
        prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, this.solidGreen);
    }

    public void setMode(int mode) throws NullPointerException {
        if (this.prism == null) {
            throw new NullPointerException("setMode() >> GoBildaPrismDriver is null! Try calling init() beforehand.");
        }

        /**
         * POSSIBLE MODES
         * 1 = solid
         * 2 = pulsing
         * 3 = flashing
         */
        switch (mode) {
            case 1: // Solid
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, this.solidGreen);
                break;

            case 2: // Pulsing
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, this.sineWaveGreen);
                break;

            case 3: // Flashing
                prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, this.blinkingGreen);
                break;
        }
    }
}
