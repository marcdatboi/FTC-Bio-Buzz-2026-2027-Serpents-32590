



package org.firstinspires.ftc.teamcode.roboticsmain.helpers;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class SerpentsMecanumDrive
{
    private DcMotor[] allMotors;
    private Telemetry telemetry;
    private boolean isHalfSpeed;
    private double flScale, frScale, blScale, brScale;


    // === Constructor ===
    public SerpentsMecanumDrive(Telemetry telemetry, DcMotor[] driveTrainMotors)
    {
        this.allMotors = driveTrainMotors;
        this.telemetry = telemetry;
        this.isHalfSpeed = false;

        // Scaling
        this.flScale = 0.8;
        this.blScale = 0.8;

        this.frScale = 1.00;
        this.brScale = 1.00;
    }

    /**
     * Calculates mecanum drive motor powers and returns them as an array.
     *
     * @param drive  Forward/backward motion (-1.0 to 1.0)
     * @param strafe Left/right motion (-1.0 to 1.0)
     * @param turn   Clockwise/counter-clockwise rotation (-1.0 to 1.0)
     * @return double array containing [frontRight, backRight, frontLeft, backLeft]
     */
    public double[] calculateMecanumPowers(double drive, double strafe, double turn) {
        // Kinematic equations for Mecanum drive
        double frontLeft  = (drive + strafe + turn) * this.flScale;
        double backLeft   = (drive - strafe + turn) * this.blScale;
        double frontRight = (drive - strafe - turn) * this.frScale;
        double backRight  = (drive + strafe - turn) * this.brScale;

        // Normalize power values so no motor exceeds 1.0
        double max = Math.max(
                Math.abs(frontLeft),
                Math.max(Math.abs(backLeft), Math.max(Math.abs(frontRight), Math.abs(backRight)))
        );

        if (max > 1.0) {
            frontLeft  /= max;
            backLeft   /= max;
            frontRight /= max;
            backRight  /= max;
        }

        if (isHalfSpeed) { // Set to 0.0 to avoid zero division error or negative nums, idk :/
            frontLeft = (frontLeft == 0.0) ? 0.0 : frontLeft / 2;
            backLeft = (frontLeft == 0.0) ? 0.0 : backLeft / 2;
            frontRight = (frontLeft == 0.0) ? 0.0 : frontRight / 2;
            backRight = (frontLeft == 0.0) ? 0.0 : backRight / 2;
        }

        telemetry.addData("FL", frontLeft);
        telemetry.addData("BL", backLeft);
        telemetry.addData("FR", frontRight);
        telemetry.addData("BR", backRight);
        telemetry.addData("IsHalfSpeed?", this.isHalfSpeed);

        // Returned in the requested order: frontRight, backRight, frontLeft, backLeft
        return new double[] { frontRight, backRight, frontLeft, backLeft };
    }

    public void toggleSlowMode() { this.isHalfSpeed = !isHalfSpeed; }
}