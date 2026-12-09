



package org.firstinspires.ftc.teamcode.roboticsmain.helpers;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.follower.Follower;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import org.firstinspires.ftc.teamcode.roboticsmain.SerpentsRobotHardware;
import org.firstinspires.ftc.teamcode.roboticsmain.helpers.interfaces.SerpentsTrajectory;

public class SerpentsTrajectoryLibrary
{
    private Follower follower;
    private SerpentsRobotHardware hardware;
    private TelemetryLogger logger;

    // Properties / Modifiers
    private double initialAutonomousDelay;


    // === Constructor ===
    public SerpentsTrajectoryLibrary
    (
            Follower follower,
            SerpentsRobotHardware hardware,
            TelemetryLogger logger,
            double initialAutonomousDelayMilliseconds
    ) {
        this.follower = follower;
        this.hardware = hardware;
        this.logger = logger;
        this.initialAutonomousDelay = initialAutonomousDelayMilliseconds;
    }


    // === Red Alliance ===
    public class Red
    {
        // NOTE: ALL Path functions are meant to be used at your alliance's starting point during autonomous (path back to start to use more stuff)
        public class NearFlower implements SerpentsTrajectory
        {
            @Override
            public Path toScore()
            {
                return Paths.curve(
                        SerpentsCoordinates.RedAlliance.Starting.leftOfFlower,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring1,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring2,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring3,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring4,
                        SerpentsCoordinates.RedAlliance.Scoring.scoringSouth
                ).linear(
                        SerpentsCoordinates.RedAlliance.Starting.leftOfFlower,
                        SerpentsCoordinates.RedAlliance.Scoring.scoringSouth
                );
            }

            @Override
            public Path toParking()
            {
                return Paths.curve(

                        // Path from scoring pos
                        SerpentsCoordinates.RedAlliance.Scoring.scoringSouth,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring1,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring2,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring3,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring4,
                        SerpentsCoordinates.RedAlliance.Starting.leftOfFlower,

                        // Go to parking
                        SerpentsCoordinates.RedAlliance.Starting.ToParking.upperParking1,
                        SerpentsCoordinates.RedAlliance.Starting.ToParking.upperParking2,
                        SerpentsCoordinates.RedAlliance.Parking.upperParking
                ).linear(
                        SerpentsCoordinates.RedAlliance.Starting.leftOfFlower,
                        SerpentsCoordinates.RedAlliance.Parking.upperParking
                );
            }

            @Override
            public Command autoRoutine()
            {
                return sequential(
                        waitMs(initialAutonomousDelay), // Delay before start
                        instant(() -> hardware.setGapServoPosition(0.0)),

                        follow(follower, toScore()),
                        instant(() -> hardware.startOuttakeSequence(0.8, 0.0)), // Ramp outtake
                        waitMs(3000),
                        instant(() -> hardware.startOuttakeSequence(0.7, -1.0)), // Shoot pollen
                        waitMs(3000),
                        instant(() -> hardware.stopOuttakeSequence()),
                        follow(follower, toParking())
                );
            }
        }

        public class NearParking implements SerpentsTrajectory
        {
            @Override
            public Path toScore() {
                return curve(

                        SerpentsCoordinates.RedAlliance.Starting.rightOfParking,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring1,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring2,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring3,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring4,
                        SerpentsCoordinates.RedAlliance.Scoring.scoringSouth
                ).linear(
                        SerpentsCoordinates.RedAlliance.Starting.rightOfParking,
                        SerpentsCoordinates.RedAlliance.Scoring.scoringSouth
                );
            }

            @Override
            public Path toParking()
            {
                return Paths.curve(

                        // Path Back to starting
                        SerpentsCoordinates.RedAlliance.Scoring.scoringSouth,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring1,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring2,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring3,
                        SerpentsCoordinates.RedAlliance.Starting.ToScoring.southScoring4,
                        SerpentsCoordinates.RedAlliance.Starting.rightOfParking,

                        // Go to Parking
                        SerpentsCoordinates.RedAlliance.Starting.ToParking.upperParking1,
                        SerpentsCoordinates.RedAlliance.Starting.ToParking.upperParking2,
                        SerpentsCoordinates.RedAlliance.Parking.upperParking
                ).linear(
                        SerpentsCoordinates.RedAlliance.Starting.rightOfParking,
                        SerpentsCoordinates.RedAlliance.Parking.upperParking
                );
            }

            @Override
            public Command autoRoutine()
            {
                return sequential(
                        waitMs(initialAutonomousDelay), // Delay before start
                        instant(() -> hardware.setGapServoPosition(0.0)),

                        follow(follower, toScore()),
                        instant(() -> hardware.startOuttakeSequence(0.8, 0.0)), // Ramp outtake
                        waitMs(3000),
                        instant(() -> hardware.startOuttakeSequence(0.7, -1.0)), // Shoot pollen
                        waitMs(3000),
                        instant(() -> hardware.stopOuttakeSequence()),
                        follow(follower, toParking())
                );
            }
        }
    }


    // === Blue Alliance ===
    public class Blue
    {
        // NOTE: ALL Path functions are meant to be used at your alliance's starting point during autonomous (path back to start to use more stuff)
        public class NearFlower implements SerpentsTrajectory
        {
            @Override
            public Path toScore()
            {
                return Paths.curve(
                        SerpentsCoordinates.BlueAlliance.Starting.leftOfFlower,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring1,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring2,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring3,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring4,
                        SerpentsCoordinates.BlueAlliance.Scoring.scoringNorth
                ).linear(
                        SerpentsCoordinates.BlueAlliance.Starting.leftOfFlower,
                        SerpentsCoordinates.BlueAlliance.Scoring.scoringNorth
                );
            }

            @Override
            public Path toParking()
            {
                return Paths.curve(

                        // Path from scoring pos
                        SerpentsCoordinates.BlueAlliance.Scoring.scoringNorth,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring1,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring2,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring3,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring4,
                        SerpentsCoordinates.BlueAlliance.Starting.leftOfFlower,

                        // Go to parking
                        SerpentsCoordinates.BlueAlliance.Starting.ToParking.upperParking1,
                        SerpentsCoordinates.BlueAlliance.Starting.ToParking.upperParking2,
                        SerpentsCoordinates.BlueAlliance.Parking.upperParking
                ).linear(
                        SerpentsCoordinates.BlueAlliance.Starting.leftOfFlower,
                        SerpentsCoordinates.BlueAlliance.Parking.upperParking
                );
            }

            @Override
            public Command autoRoutine()
            {
                return sequential(
                        waitMs(initialAutonomousDelay), // Delay before start
                        instant(() -> hardware.setGapServoPosition(0.0)),

                        follow(follower, toScore()),
                        instant(() -> hardware.startOuttakeSequence(0.8, 0.0)), // Ramp outtake
                        waitMs(3000),
                        instant(() -> hardware.startOuttakeSequence(0.7, -1.0)), // Shoot pollen
                        waitMs(3000),
                        instant(() -> hardware.stopOuttakeSequence()),
                        follow(follower, toParking())
                );
            }
        }

        public class NearParking implements SerpentsTrajectory
        {
            @Override
            public Path toScore() {
                return curve(

                        SerpentsCoordinates.BlueAlliance.Starting.rightOfParking,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring1,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring2,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring3,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring4,
                        SerpentsCoordinates.BlueAlliance.Scoring.scoringNorth
                ).linear(
                        SerpentsCoordinates.BlueAlliance.Starting.rightOfParking,
                        SerpentsCoordinates.BlueAlliance.Scoring.scoringNorth
                );
            }

            @Override
            public Path toParking()
            {
                return Paths.curve(

                        // Path Back to starting
                        SerpentsCoordinates.BlueAlliance.Scoring.scoringNorth,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring1,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring2,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring3,
                        SerpentsCoordinates.BlueAlliance.Starting.ToScoring.northScoring4,
                        SerpentsCoordinates.BlueAlliance.Starting.rightOfParking,

                        // Go to Parking
                        SerpentsCoordinates.BlueAlliance.Starting.ToParking.upperParking1,
                        SerpentsCoordinates.BlueAlliance.Starting.ToParking.upperParking2,
                        SerpentsCoordinates.BlueAlliance.Parking.upperParking
                ).linear(
                        SerpentsCoordinates.BlueAlliance.Starting.rightOfParking,
                        SerpentsCoordinates.BlueAlliance.Parking.upperParking
                );
            }

            @Override
            public Command autoRoutine()
            {
                return sequential(
                        waitMs(initialAutonomousDelay), // Delay before start
                        instant(() -> hardware.setGapServoPosition(0.0)),

                        follow(follower, toScore()),
                        instant(() -> hardware.startOuttakeSequence(0.8, 0.0)), // Ramp outtake
                        waitMs(3000),
                        instant(() -> hardware.startOuttakeSequence(0.7, -1.0)), // Shoot pollen
                        waitMs(3000),
                        instant(() -> hardware.stopOuttakeSequence()),
                        follow(follower, toParking())
                );
            }
        }
    }
}
