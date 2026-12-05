package org.firstinspires.ftc.teamcode.PedroPathing;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.Encoder;
import com.pedropathing.revhub.localizers.RevHubIMU;
import com.pedropathing.revhub.localizers.TwoWheelConfig;
import com.pedropathing.revhub.localizers.TwoWheelLocalizer;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

@Config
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
        c.xPodName.set("leftFront");
        c.yPodName.set("rightFront");
        c.imuName.set("imu");
        c.xPodOffset.set(14.57547173342909);
        c.yPodOffset.set(-0.7752693994429594);
        c.forwardTicksToInches.set(0.0019323619860788558);
        c.strafeTicksToInches.set(0.0077965911571309275/3);
        c.xPodDirection.set(Encoder.FORWARD);
        c.yPodDirection.set(Encoder.FORWARD);
        c.imu.set(new RevHubIMU(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.LEFT
        )));
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.23);
                Controller secondaryTranslationalForward = Controller.proportional(0.1192);
                Controller primaryTranslationalLateral = Controller.proportional(0.340203);
                Controller secondaryTranslationalLateral = Controller.proportional(0.4106);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.012019578320970769));
                c.brake.set(Controller.proportionalFeedforward(0.010216641572825152));

                c.headingFeedback.set(Controller.proportional(0.8755));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.08340079027547809, 0.0021493056548504905));

                c.linearBrakeCoefficients.set(Matrix.diag(0.286449964003991, 0.027563281728188737));
                c.quadraticBrakeCoefficients.set(Matrix.diag(-0.002148872349942954, 6.829066256956278E-4));

                c.maxAchievableForwardVelocity.set(43.51310909586795);
                c.maxAchievableStrafeVelocity.set(159.11334369583054);
                c.naturalForwardDeceleration.set(468.44328257891647);
                c.naturalStrafeDeceleration.set(141.87822147743964);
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