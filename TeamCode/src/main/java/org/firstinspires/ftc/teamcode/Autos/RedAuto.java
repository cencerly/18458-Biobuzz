package org.firstinspires.ftc.teamcode.Autos;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.PedroPathing.Constants;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Linkage;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter;

@Autonomous(name = "RedAuto")
public class RedAuto extends OpMode {

    private Follower follower;
    static Intake intake;
    Linkage linkage;
    Timer timer;
    Shooter shooter;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose preload = poseFactory.of(58.1368, 10, 90);
    private final Pose preload_2 = poseFactory.of(8.5649, 9.8451, 180);
    private final Pose preload_2Segment1Start = poseFactory.of(8.5649, 9.8451, 90);
    private final Pose preload_2Segment1End = poseFactory.of(8.5649, 9.8451, 180);
    private final Pose preload_2Segment2Heading = poseFactory.of(8.5649, 9.8451, 180);
    private final Pose collectStart = poseFactory.of(8.5649, 9.8451, 180);
    private final Pose collect = poseFactory.of(47.1721, 123.9258, 90);
    private final Pose shoot = poseFactory.of(47.2255, 131.5152, 90);
    private final Pose park = poseFactory.of(8.0014, 107.9685, 90);

    public Path preload() {
        return Paths.line(preload, preload_2).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(preload_2Segment1Start, preload_2Segment1End)).until(1, Interpolator.constant(preload_2Segment2Heading)));
    }

    public Path collect() {
        return Paths.line(collectStart, collect).linear(collectStart, collect);
    }

    public Path shoot() {
        return Paths.line(collect, shoot).constant(shoot);
    }

    public Path park() {
        return Paths.line(shoot, park).constant(park);
    }

        private Command autoRoutine() {
            return sequential(
                    Rev(),
                    Shoot(),
                    Stop(),
                    Intake()

            );
        }

        protected Command Rev() {
        return instant(() -> shooter.runShooter());
        }

        protected Command Intake() {
            return instant(() -> intake.intake());
        }

        protected Command FlowerIntake() {
            return instant(() -> {
                linkage.down();
                intake.intake();
            });
        }
        protected Command Shoot() {
            return sequential(
                    waitUntil(() -> shooter.currentRPM > 600), //CHANGE NUMBER
                    instant(() -> intake.intake())
            );
        }

        protected Command Stop() {
            return instant(() -> {
                shooter.stopShooter();
                intake.stop();
                linkage.up();
            });
        }

            @Override
        public void init() {
            intake.init(hardwareMap);
            timer = new Timer();
            shooter = new Shooter();
            linkage = new Linkage();

            Scheduler.reset();
            follower = Constants.create(hardwareMap);
            follower.setPose(preload);
            follower.update();
        }
        @Override
        public void start() {
            schedule(autoRoutine());
        }

        @Override
        public void loop() {
            follower.update();
            Scheduler.execute();
        }
}