package org.firstinspires.ftc.teamcode.Autos;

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
import com.qualcomm.hardware.ams.AMSColorSensor;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.PedroPathing.Constants;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Linkage;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.Stopper;

@Autonomous(name = "BlueAuto")
public class BlueAuto extends OpMode {
    private Follower follower;
    Limelight3A limelight;
    static Intake intake;
    Linkage linkage;
    Timer timer;
    Shooter shooter;
    Stopper stopper;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(86.1987, 139.4639, 90);
    private final Pose intake1 = poseFactory.of(139, 139, 0);
    private final Pose intake1Segment1Start = poseFactory.of(139, 139, 270);
    private final Pose intake1Segment1End = poseFactory.of(139, 139, 0);
    private final Pose intake1Segment2Start = poseFactory.of(139, 139, 0);
    private final Pose intake1Segment2End = poseFactory.of(139, 139, 0);
    private final Pose shoot1Start = poseFactory.of(139, 139, 0);
    private final Pose shoot1 = poseFactory.of(94.5066, 19.5749, 270);
    private final Pose intake2 = poseFactory.of(95.1816, 1.5722, 270);
    private final Pose park = poseFactory.of(136.7208, 22.7597, 270);

    public Path intake1() {
        return Paths.line(start, intake1).heading(Interpolator.piecewise().until(0.4971, Interpolator.linear(intake1Segment1Start, intake1Segment1End)).until(1, Interpolator.linear(intake1Segment2Start, intake1Segment2End)));
    }

    public Path shoot1() {
        return Paths.line(shoot1Start, shoot1).linear(shoot1Start, shoot1);
    }

    public Path intake2() {
        return Paths.line(shoot1, intake2).constant(intake2);
    }

    public Path park() {
        return Paths.line(intake2, park).constant(park);
    }

    private Command Auto() {
        return sequential(
                waitMs(400),
                intake.Intaker(),
                waitMs(400),
                follow(follower, intake1())
        );
    }

    public static CommandBuilder Intake () {return Commands.instant(() -> intake.intake());

    }


//    private Command FirstTip() {
//        return sequential(
//
//        );

    @Override
    public void init() {
        intake = new Intake();
        intake.init(hardwareMap);
        timer = new Timer();
        shooter = new Shooter();
        linkage = new Linkage();
        stopper = new Stopper();
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

}
    @Override
    public void start() {
        schedule(Auto());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
    }
}
