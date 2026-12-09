















package org.firstinspires.ftc.teamcode.roboticsmain.autonomous;
import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.Paths;
import com.pedropathing.paths.Path;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.Tuning;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.util.ElapsedTime;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.roboticsmain.SerpentsRobotHardware;
import org.firstinspires.ftc.teamcode.roboticsmain.helpers.SerpentsCoordinates;
import org.firstinspires.ftc.teamcode.roboticsmain.helpers.SerpentsMathHelper;
import org.firstinspires.ftc.teamcode.roboticsmain.helpers.SerpentsTrajectoryLibrary;
import org.firstinspires.ftc.teamcode.roboticsmain.helpers.TelemetryLogger;
import org.firstinspires.ftc.teamcode.roboticsmain.helpers.interfaces.SerpentsTrajectory;

import java.nio.channels.spi.SelectorProvider;

@Autonomous(name = "BlueAutonomousNearFlower")
public class SerpentsBlueAutonomousNearFlower extends LinearOpMode
{
    private Follower follower;
    private PoseFactory p;
    private TelemetryLogger logger;
    private SerpentsRobotHardware hardware;

    // Trajectory Library
    private SerpentsTrajectoryLibrary trajLib;
    private SerpentsTrajectoryLibrary.Blue currentAlliance;
    private SerpentsTrajectoryLibrary.Blue.NearFlower nearFlower;


    @Override
    public void runOpMode()
    {
        Scheduler.reset();
        this.p = PoseFactory.degrees();
        this.follower = Constants.create(hardwareMap);
        this.logger = new TelemetryLogger(this.follower, telemetry);
        this.hardware = new SerpentsRobotHardware(hardwareMap, telemetry);

        // Trajectory library
        this.trajLib = new SerpentsTrajectoryLibrary(this.follower, this.hardware, this.logger, 0.0);
        this.currentAlliance = this.trajLib.new Blue();
        this.nearFlower = this.currentAlliance.new NearFlower();

        this.hardware.initialize();
        this.follower.setPose(SerpentsCoordinates.BlueAlliance.Starting.leftOfFlower);

        while (!isStarted() && !isStopRequested())
        {
            this.follower.update();
            telemetry.addLine("Autonomous initializing, please wait at least a few seconds :3");
            this.logger.displayCurrentPosition();
            telemetry.update();
        }

        // Scheduling Routines
        schedule(this.nearFlower.autoRoutine());


//      --- Wait For Start ---
        waitForStart();
        hardware.setGapServoPosition(0.0); // Reset Position

        while (opModeIsActive() && !isStopRequested())
        {
            follower.update();
            Scheduler.execute();

            // Telemetry Stuff
            this.logger.displayCurrentPosition();
            telemetry.update();
        }
    }
}
