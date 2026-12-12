package org.firstinspires.ftc.teamcode.roboticsmain;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.roboticsmain.helpers.HuskyLensHelper;
import org.firstinspires.ftc.teamcode.roboticsmain.helpers.SerpentsMecanumDrive;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

@TeleOp(name = "SerpentsTeleOpMode", group = "OpMode")
public class SerpentsTeleOpMode extends LinearOpMode {

    // Rising Edge Booleans
    boolean risingEdgeA, risingEdgeB, risingEdgeX, risingEdgeY;
    boolean risingEdgeLeftTrigger, risingEdgeRightTrigger;
    boolean risingEdgeLeftBumper, risingEdgeRightBumper;
    boolean risingEdgeDpadUp, risingEdgeDpadDown;

    // Button Mappings
    boolean buttonA, buttonB, buttonX, buttonY;
    boolean leftTrigger, rightTrigger;
    boolean leftBumper, rightBumper;
    boolean upDpad, downDpad;
    double leftStickY, rightStickX, leftStickX;

    // Hardware & Helpers
    SerpentsRobotHardware hardware;
    SerpentsMecanumDrive drivetrain;
    HuskyLensHelper huskyLensHelper;

    // Button Mappings
    Map<BooleanSupplier, Runnable> buttonMappings;

    @Override
    public void runOpMode()
    {
        this.hardware = new SerpentsRobotHardware(hardwareMap, telemetry);
        this.huskyLensHelper = new HuskyLensHelper(this, this.hardware);
        this.hardware.initialize();
        this.huskyLensHelper.init();

        drivetrain = new SerpentsMecanumDrive(telemetry, this.hardware.getAllMovementMotors());
        buttonMappings = new HashMap<>();
        enableMappings();

        waitForStart();
        hardware.resetServoPosition();

        while (opModeIsActive() && !isStopRequested())
        {
            resetTemp();
            this.huskyLensHelper.enableColorSorting();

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
    void bindTo(BooleanSupplier buttonState, Runnable action) {
        buttonMappings.put(buttonState, action);
    }

    /**
     * Iterates through all button mappings and executes the lambda
     * for any entry whose boolean key is true.
     */
    void executeMappings() {
        for (Map.Entry<BooleanSupplier, Runnable> entry : buttonMappings.entrySet()) {
            if (entry.getKey().getAsBoolean()) {
                entry.getValue().run();
            }
        }
    }

    // Responsible for binding everything to their respective buttons :>
    void enableMappings() {
        // A - Intake (Forward)
        bindTo(() -> risingEdgeA, () -> {
            hardware.hasPressedA = true;
            hardware.startIntakeSequence(-1.0, 1.0);
        });

        // Left Trigger - Outtake (Forward + Weak)
        bindTo(() -> risingEdgeLeftTrigger, () -> {
            hardware.startOuttakeSequence(0.6, 1.0);
            hardware.hasPressedLeftTrigger = true;
        });

        // Right Trigger - Outtake (Forward + Strong)
        bindTo(() -> risingEdgeRightTrigger, () -> {
            hardware.startOuttakeSequence(1.0, 1.0);
            hardware.hasPressedRightTrigger = true;
        });

        // X - Outtake (Reverse)
        bindTo(() -> risingEdgeX, () -> {
            hardware.startOuttakeSequence(-0.7, -1.0);
            hardware.hasPressedX = true;
        });

        // Y - Intake (Reverse)
        bindTo(() -> risingEdgeY, () -> {
            hardware.startIntakeSequence(1.0, -1.0);
            hardware.hasPressedY = true;
        });

        // Left Bumper - Nectar
        bindTo(() -> risingEdgeLeftBumper, () -> {
            hardware.setGapServoPosition(0.5);
            hardware.leftBumperTimer.reset();
            hardware.hasPressedLeftBumper = true;
            hardware.canPressLeftBumper = false;
        });

        // Right Bumper - Pollen
        bindTo(() -> risingEdgeRightBumper, () -> {
            hardware.setGapServoPosition(0.0); // 0.95
            hardware.rightBumperTimer.reset();
            hardware.hasPressedRightBumper = true;
            hardware.canPressRightBumper = false;
        });

        // B - Start Slow mode
        bindTo(() -> risingEdgeB, () -> {
            drivetrain.toggleSlowMode();
            hardware.hasPressedB = true;
        });

        // D-pad DOWN - Lowers Arm
        bindTo(() -> risingEdgeDpadDown, () -> {
            hardware.getUpperArmServo().setPosition(1.0);
            hardware.getLowerArmServo().setPosition(0.0);
            hardware.hasPressedDpadDown = true;
        });

        // D-pad UP - Raises Arm
        bindTo(() -> risingEdgeDpadUp, () -> {
            hardware.getUpperArmServo().setPosition(0.75);
            hardware.getLowerArmServo().setPosition(0.95);
            hardware.hasPressedDpadUp = true;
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
        upDpad = gamepad1.dpad_up;
        downDpad = gamepad1.dpad_down;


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
        risingEdgeDpadUp = upDpad && !hardware.hasPressedDpadUp;
        risingEdgeDpadDown = downDpad && !hardware.hasPressedDpadDown;

        // Store current state for next frame comparison
        hardware.hasPressedA = false;
        hardware.hasPressedB = false;
        hardware.hasPressedX = false;
        hardware.hasPressedY = false;
        hardware.hasPressedLeftTrigger = false;
        hardware.hasPressedRightTrigger = false;
        hardware.hasPressedLeftBumper = false;
        hardware.hasPressedRightBumper = false;
        hardware.hasPressedDpadUp = false;
        hardware.hasPressedDpadDown = false;

        // Right Bumper Cooldown
        if (!hardware.canPressRightBumper && hardware.rightBumperTimer.milliseconds() >= 500) { hardware.canPressRightBumper = true; }

        // Left Bumper Cooldown
        if (!hardware.canPressLeftBumper && hardware.leftBumperTimer.milliseconds() >= 500) { hardware.canPressLeftBumper = true; }

        // Stop intake & outtake
        if (!rightTrigger || !leftTrigger) {
            hardware.stopOuttakeSequence();
        }

        if (!buttonA || !buttonY) {
            hardware.stopIntakeSequence();
        }

        // Telemetry stuff
        telemetry.update();
    }
}
