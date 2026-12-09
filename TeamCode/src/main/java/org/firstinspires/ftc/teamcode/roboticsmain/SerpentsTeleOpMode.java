package org.firstinspires.ftc.teamcode.roboticsmain;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.roboticsmain.helpers.SerpentsMecanumDrive;

import java.util.HashMap;
import java.util.Map;

@TeleOp(name = "SerpentsTeleOpMode", group = "OpMode")
public class SerpentsTeleOpMode extends LinearOpMode {

    // Rising Edge Booleans
    boolean risingEdgeA, risingEdgeB, risingEdgeX, risingEdgeY;
    boolean risingEdgeLeftTrigger, risingEdgeRightTrigger;
    boolean risingEdgeLeftBumper, risingEdgeRightBumper;

    // Button Mappings
    boolean buttonA, buttonB, buttonX, buttonY;
    boolean leftTrigger, rightTrigger;
    boolean leftBumper, rightBumper;
    double leftStickY, rightStickX, leftStickX;

    // Hardware & Helpers
    SerpentsRobotHardware hardware;
    SerpentsMecanumDrive drivetrain;

    // Button Mappings
    Map<Boolean, Runnable> buttonMappings;

    @Override
    public void runOpMode()
    {
        this.hardware = new SerpentsRobotHardware(hardwareMap, telemetry);
        this.hardware.initialize();

        drivetrain = new SerpentsMecanumDrive(telemetry, this.hardware.getAllMovementMotors());
        buttonMappings = new HashMap<>();

        waitForStart();
        enableMappings();
        while (opModeIsActive() && !isStopRequested())
        {
            resetTemp();

            // Bind buttons & Mecanum Drive
            double[] mecanumPowers = drivetrain.calculateMecanumPowers(leftStickY, leftStickX, rightStickX);
            hardware.setMotorPowers(mecanumPowers);

            // Execute button mappings
            executeMappings();
        }
    }

    /**
     * Binds a button state to a lambda action.
     * When the button state is true, the associated lambda will be executed by executeMappings().
     *
     * @param buttonState The boolean condition to check (e.g., buttonA, risingEdgeB)
     * @param action      The Runnable lambda to execute when buttonState is true
     */
    void bindTo(boolean buttonState, Runnable action) {
        buttonMappings.put(buttonState, action);
    }

    /**
     * Iterates through all button mappings and executes the lambda
     * for any entry whose boolean key is true.
     */
    void executeMappings() {
        for (Map.Entry<Boolean, Runnable> entry : buttonMappings.entrySet()) {
            if (entry.getKey()) {
                entry.getValue().run();
            }
        }
    }

    // Responsible for binding everything to their respective buttons :>
    void enableMappings() {
        // A - Intake (Forward)
        bindTo(risingEdgeA, () -> {
            hardware.startIntakeSequence(-1.0, 1.0);
        });

        // Left Trigger - Outtake (Forward + Weak)
        bindTo(risingEdgeLeftTrigger, () -> {
            hardware.startOuttakeSequence(0.6, 1.0);
        });

        // Right Trigger - Outtake (Forward + Strong)
        bindTo(risingEdgeRightTrigger, () -> {
            hardware.startOuttakeSequence(1.0, 1.0);
        });

        // X - Outtake (Reverse)
        bindTo(risingEdgeX, () -> {
            hardware.startOuttakeSequence(-0.5, -1.0);
        });

        // Y - Intake (Reverse)
        bindTo(risingEdgeY, () -> {
            hardware.startIntakeSequence(1.0, -1.0);
        });

        // Left Bumper - Nectar
        bindTo(risingEdgeLeftBumper, () -> {
            hardware.setGapServoPosition(0.27);
            hardware.leftBumperTimer.reset();
        });

        // Right Bumper - Pollen
        bindTo(risingEdgeRightBumper, () -> {
            hardware.setGapServoPosition(0.0);
            hardware.rightBumperTimer.reset();
        });

        // B - Start Slow mode
        bindTo(risingEdgeB, () -> {
            drivetrain.toggleSlowMode();
        });


    }

    void resetTemp() {
        // Buttonzz
        buttonA = gamepad1.a;
        buttonB = gamepad1.b;
        buttonX = gamepad1.x;
        buttonY = gamepad1.y;
        leftTrigger = gamepad1.left_trigger >= 0.5;
        rightTrigger = gamepad1.right_trigger >= 0.5;
        leftBumper = gamepad1.left_bumper;
        rightBumper = gamepad1.right_bumper;

        // Movement
        leftStickY = -gamepad1.left_stick_y;
        rightStickX = gamepad1.right_stick_x;
        leftStickX = gamepad1.left_stick_x;

        // Detect rising edges (pressed this frame, not previous frame)
        risingEdgeA = buttonA && !hardware.hasPressedA;
        risingEdgeB = buttonB && !hardware.hasPressedB;
        risingEdgeX = buttonX && !hardware.hasPressedX;
        risingEdgeY = buttonY && !hardware.hasPressedY;
        risingEdgeLeftTrigger = leftTrigger && !hardware.hasPressedLeftTrigger;
        risingEdgeRightTrigger = rightTrigger && !hardware.hasPressedRightTrigger;
        risingEdgeLeftBumper = leftBumper && !hardware.hasPressedLeftBumper && hardware.canPressLeftBumper;
        risingEdgeRightBumper = rightBumper && !hardware.hasPressedRightBumper && hardware.canPressRightBumper;

        // Store current state for next frame comparison
        hardware.hasPressedA = buttonA;
        hardware.hasPressedB = buttonB;
        hardware.hasPressedX = buttonX;
        hardware.hasPressedY = buttonY;
        hardware.hasPressedLeftTrigger = leftTrigger;
        hardware.hasPressedRightTrigger = rightTrigger;
        hardware.hasPressedLeftBumper = leftBumper;
        hardware.hasPressedRightBumper = rightBumper;

        // Right Bumper Cooldown
        if (!hardware.canPressRightBumper && hardware.rightBumperTimer.milliseconds() >= 500) { hardware.canPressRightBumper = true; }

        // Left Bumper Cooldown
        if (!hardware.canPressLeftBumper && hardware.leftBumperTimer.milliseconds() >= 500) { hardware.canPressLeftBumper = true; }

        // Telemetry stuff
        telemetry.update();
    }
}
