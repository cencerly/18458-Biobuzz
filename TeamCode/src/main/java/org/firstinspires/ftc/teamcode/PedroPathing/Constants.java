package org.firstinspires.ftc.teamcode.PedroPathing;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.Encoder;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.revhub.localizers.RevHubIMU;
import com.pedropathing.revhub.localizers.TwoWheelConfig;
import com.pedropathing.revhub.localizers.TwoWheelLocalizer;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Constants {
    public static MecanumConfig driveConfig = new MecanumConfig(
            c -> {
                c.frontLeftName.set("leftFront");
                c.backLeftName.set("leftBack");
                c.frontRightName.set("rightFront");
                c.backRightName.set("rightBack");
                c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
                c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
                c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
                c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
            }
    );

    public static TwoWheelConfig localizerConfig = new TwoWheelConfig(c -> {
        c.xPodName.set("rightFront");
        c.yPodName.set("leftFront");
        c.imuName.set("imu");
        c.xPodOffset.set(-5.759954102387349);
        c.yPodOffset.set(-1.1186650037283774);
        c.forwardTicksToInches.set(0.0019532674117667104);
        c.strafeTicksToInches.set(0.0019460258452131988);
        c.xPodDirection.set(Encoder.FORWARD);
        c.yPodDirection.set(Encoder.FORWARD);
        c.imu.set(new RevHubIMU(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.LEFT
        )));
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.4737096060034103);
                Controller secondaryTranslationalForward = Controller.proportional(0.17502304166446647);
                Controller primaryTranslationalLateral = Controller.proportional(3.656699305095606);
                Controller secondaryTranslationalLateral = Controller.proportional(1.3510526844278654);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.020999436711100355));
                c.brake.set(Controller.proportionalFeedforward(0.017849521204435302));

                c.headingFeedback.set(Controller.proportional(127.61404758424594));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05970589109626208, 0.004386251336412017));

                c.linearBrakeCoefficients.set(Matrix.diag(0.012811337627609085, 0.0046793730458264664));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0036129804309560304, 0.0028945575926683097));

                c.maxAchievableForwardVelocity.set(59.083727950531646);
                c.maxAchievableStrafeVelocity.set(46.96156086028383);
                c.naturalForwardDeceleration.set(50.09979471216294);
                c.naturalStrafeDeceleration.set(69.33401782093298);
            }
    );

    public static Follower create(HardwareMap hardwareMap) {
        return new Follower(
                new TwoWheelLocalizer(hardwareMap, localizerConfig),
                new Mecanum(hardwareMap, driveConfig),
                new Foresight(foresightConfig)
        );
    }
}