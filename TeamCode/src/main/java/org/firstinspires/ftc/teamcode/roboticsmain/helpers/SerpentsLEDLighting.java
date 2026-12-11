



package org.firstinspires.ftc.teamcode.roboticsmain.helpers;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Prism.Color;
import org.firstinspires.ftc.teamcode.Prism.PrismAnimations;
import org.firstinspires.ftc.teamcode.Prism.GoBildaPrismDriver;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SerpentsLEDLighting
{
    private final HardwareMap hwMap;
    private GoBildaPrismDriver prism;
    private Telemetry tm;
    private int ledAmount;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final PrismAnimations.SineWave green = new PrismAnimations.SineWave(
            Color.GREEN,
            Color.TRANSPARENT
    );

    // Time Metrics & Values
    private ElapsedTime durationTimer;
    private ElapsedTime updateTimer;
    private int currentBrightness; // 0 - 100
    private float fadeDurationMilliseconds;
    private float updateAfterMilliseconds;
    private boolean isFadingIn;
    private boolean hasStarted;

    public SerpentsLEDLighting(int ledAmount, HardwareMap hwMap, Telemetry tm) {
        this.hwMap = hwMap;
        this.tm = tm;
        this.ledAmount = ledAmount;
        this.currentBrightness = 0;

        // Fading Stuff
        this.fadeDurationMilliseconds = 500.0f;
        this.updateAfterMilliseconds = 10.0f;
        this.isFadingIn = true;
        this.hasStarted = false;
        this.durationTimer = new ElapsedTime();
        this.updateTimer = new ElapsedTime();
    }

    public void init() {
        prism = hwMap.get(GoBildaPrismDriver.class, "prism"); // E3
        prism.clearAllAnimations();

        // Set up solid green from LED 0 to LED 23 (24 LEDs total)
        this.green.setStartIndex(0);
        this.green.setStopIndex(this.ledAmount - 1);
        prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, this.green);
    }

    public void enableFlash() {


        // --- FADE IN ---
        if (this.isFadingIn) {
            this.tm.addLine("LED's Fading In...");
            if (!hasStarted) {
                this.durationTimer.reset(); // Start duration timer
                this.updateTimer.reset(); // Start update timer
                this.hasStarted = true;
            }

            // Fade in updater
            if (this.durationTimer.milliseconds() <= this.fadeDurationMilliseconds && // less than duration ms
                this.updateTimer.milliseconds() >= updateAfterMilliseconds // Update every x ms
            ) {
                this.updateTimer.reset(); // Reset to refresh cooldown
                this.currentBrightness = Range.clip(this.currentBrightness + 10, 0, 100);
                this.green.setBrightness(this.currentBrightness);
                this.prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, this.green);
            }

            // Fade in stopper
            if (this.durationTimer.milliseconds() >= this.fadeDurationMilliseconds) {
                this.isFadingIn = false;
                this.hasStarted = false;
                this.currentBrightness = 100;
            }
            return;
        }
        this.tm.addLine("LED's Fading Out...");


        // --- FADE OUT ---
        if (!hasStarted) {
            this.durationTimer.reset();
            this.updateTimer.reset();
            this.hasStarted = true;
        }

        // Fade out updater
        if (this.durationTimer.milliseconds() <= this.fadeDurationMilliseconds &&
            this.updateTimer.milliseconds() >= updateAfterMilliseconds
        ) {
            this.updateTimer.reset();
            this.currentBrightness = Range.clip(this.currentBrightness - 10, 0, 100);
            this.green.setBrightness(this.currentBrightness);
            this.prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0, this.green);
        }

        // Fade out stopper
        if (this.durationTimer.milliseconds() >= this.fadeDurationMilliseconds) {
            this.isFadingIn = true;
            this.hasStarted = false;
            this.currentBrightness = 0;
        }
    }
}
