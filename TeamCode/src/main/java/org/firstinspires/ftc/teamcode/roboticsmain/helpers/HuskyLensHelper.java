



package org.firstinspires.ftc.teamcode.roboticsmain.helpers;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.roboticsmain.SerpentsRobotHardware;

public class HuskyLensHelper
{
    // Color ID constants
    public static final int ID_RED = 1;
    public static final int ID_BLUE = 2;
    public static final int ID_YELLOW = 3;

    // HuskyLens device
    private HuskyLens huskyLens;

    // Color detection state
    private boolean redDetected = false;
    private boolean blueDetected = false;
    private boolean yellowDetected = false;

    // More references
    private LinearOpMode opMode;
    private SerpentsRobotHardware robotHardware;
    private HardwareMap hwMap;

    /**
     * Constructor
     * @param hwmap The hardwareMap containing the HuskyLens device
     * @param opModeRef Reference to the parent LinearOpMode for telemetry
     */
    public HuskyLensHelper(HardwareMap hwmap, LinearOpMode opModeRef, SerpentsRobotHardware robotHardware) {
        this.opMode = opModeRef;
        this.robotHardware = robotHardware;
        this.hwMap = hwmap;
    }

    /**
     * Initializes the HuskyLens and sets it to COLOR_RECOGNITION mode.
     */
    public void init() {
        this.huskyLens = this.hwMap.get(HuskyLens.class, "huskyLens");

        // Check communication with device
        if (!huskyLens.knock()) {
            opMode.telemetry.addData("HuskyLens", "Problem communicating with " + huskyLens.getDeviceName());
        } else {
            opMode.telemetry.addData("HuskyLens", "Initialized and ready!");
        }

        // Set algorithm to color recognition
        huskyLens.selectAlgorithm(HuskyLens.Algorithm.COLOR_RECOGNITION);

        // Reset all color detection booleans
        redDetected = false;
        blueDetected = false;
        yellowDetected = false;
    }

    /**
     * Checks for colored blocks and returns a boolean array indicating which colors were detected.
     * Array order: [RED, BLUE, YELLOW]
     *
     * @return boolean[] array of detected colors
     */
    public boolean[] checkBlock() {

        // Reset detection state
        redDetected = false;
        blueDetected = false;
        yellowDetected = false;

        HuskyLens.Block[] blocks = huskyLens.blocks();
        opMode.telemetry.addData("Block Count", blocks.length);

        for (HuskyLens.Block block : blocks) {
            opMode.telemetry.addData("Block", block.toString());

            if (block.id == ID_RED) {
                redDetected = true;
            } else if (block.id == ID_BLUE) {
                blueDetected = true;
            } else if (block.id == ID_YELLOW) {
                yellowDetected = true;
            }
        }

        return new boolean[] { redDetected, blueDetected, yellowDetected };
    }

    public void enableColorSorting() {
        boolean[] colorsSeen = checkBlock(); // RED BLUE YELLOW

        for (int i = 0; i < colorsSeen.length; i++) {
            if (colorsSeen[i]) {
                switch (i) {
                    case 0: // RED
                        robotHardware.setGapServoPosition(0.5);
                        break;

                    case 1: // BLUE
                        robotHardware.setGapServoPosition(0.5);
                        break;

                    case 2: // YELLOW
                        robotHardware.setGapServoPosition(1.0);
                        break;
                }
            }
        }
    }


}
