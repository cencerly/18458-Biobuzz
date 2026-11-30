package org.firstinspires.ftc.teamcode.Autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.pedropathing.utils.Timer;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.PedroPathing.Constants;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Linkage;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter;

@Autonomous(name = "BlueAuto")
public class BlueAuto extends OpMode {

    private Follower follower;
    Limelight3A limelight;
    Intake intake;
    Linkage linkage;
    Timer timer;
    Shooter shooter;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(86, 139, 90);
    private final Pose intake1 = poseFactory.of(139, 139, 0);
    private final Pose intake1Segment1Start = poseFactory.of(139, 139, 270);
    private final Pose intake1Segment1End = poseFactory.of(139, 139, 0);
    private final Pose intake1Segment2Start = poseFactory.of(139, 139, 0);
    private final Pose intake1Segment2End = poseFactory.of(139, 139, 0);
    private final Pose shoot2Start = poseFactory.of(139, 139, 0);
    private final Pose shoot2 = poseFactory.of(97.9424, 17.7666, 120);
    private final Pose intake2 = poseFactory.of(95.1816, 1.5722, -99.6748);
    private final Pose shoot3Start = poseFactory.of(95.1816, 1.5722, 259);
    private final Pose shoot3 = poseFactory.of(85.0092, 17.1236, 90);
    private final Pose park = poseFactory.of(136.7208, 22.7597, 90);

    private final Pose flower = poseFactory.of(137, 94, 180);
    private final Pose flowerControl1 = poseFactory.of(107.1849, 90.2922, 0);

    public Path flower() {
        return Paths.curve(start, flowerControl1, flower).linear(start, flower);
    }
    public Path intake1() {
        return Paths.line(start, intake1).heading(Interpolator.piecewise().until(0.4971, Interpolator.linear(intake1Segment1Start, intake1Segment1End)).until(1, Interpolator.linear(intake1Segment2Start, intake1Segment2End)));
    }

    public Path shoot2() {
        return Paths.line(shoot2Start, shoot2).linear(shoot2Start, shoot2);
    }

    public Path intake2() {
        return Paths.line(shoot2, intake2).tangent();
    }

    public Path shoot3() {
        return Paths.line(shoot3Start, shoot3).linear(shoot3Start, shoot3);
    }

    public Path park() {
        return Paths.line(shoot3, park).constant(park);
    }

    public Path Shoot1() {
        return Paths.line(intake1, start).linear(intake1, start);
    }

    private Command Preload() {
        return sequential(
                Rev(),
                Shoot(),
                waitMs(1000),
                Stop(),
                MissPreload()
        );
    }

    private Command FirstTip() {
        return sequential(
                Intake(),
                follow(follower, intake1()),
                Stop(),
                Rev(),
                follow(follower, shoot2()),
                Shoot(),
                waitMs(1000),
                Stop(),
                FlowerIntake(),
                follow(follower, intake2()),
                Stop(),
                Rev(),
                follow(follower, shoot3()),
                Stop(),
                follow(follower, park())
        );
    }

    private Command MissFirstTip() {
        return sequential(
                Intake(),
                follow(follower, intake1()),
                Stop(),
                Rev(),
                follow(follower, Shoot1()),
                Shoot(),
                waitMs(1000),
                Stop(),
                FlowerIntake(),
                follow(follower, flower()),
                Stop(),
                Rev(),
                follow(follower, shoot2()),
                Shoot(),
                waitMs(1000),
                Stop(),
                FlowerIntake(),
                follow(follower, intake2()),
                Stop(),
                Rev(),
                follow(follower, shoot3()),
                waitMs(1000),
                Stop(),
                follow(follower, park())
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
            linkage.rest();
        });
    }

    protected Command MissPreload() {
        LLResult llResult = limelight.getLatestResult();
        return conditional(
        () -> llResult.getTy() >= 50,
                FirstTip(),
                MissFirstTip()
        );}
    @Override
    public void init() {
        intake = new Intake();
        timer = new Timer();
        shooter = new Shooter();
        linkage = new Linkage();
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(intake1);
        follower.update();

    }

    @Override
    public void start() {
        schedule(Preload());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
    }
}
