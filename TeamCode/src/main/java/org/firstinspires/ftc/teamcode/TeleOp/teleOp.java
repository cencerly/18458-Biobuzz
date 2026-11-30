package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Linkage;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;

@TeleOp (name = "TeleOp")
public class teleOp extends LinearOpMode  {
    @Override
    public void runOpMode() throws InterruptedException {
        DT dt = new DT(this);
        Shooter shooter = new Shooter();
        Intake intake = new Intake();
        Linkage linkage = new Linkage();
        Turret turret = new Turret();

        waitForStart();

        while (opModeIsActive()) {

            dt.teleop();
            intake.init(hardwareMap);
            linkage.init(hardwareMap);
            turret.init(hardwareMap);
            shooter.init(hardwareMap);

            if (gamepad1.right_bumper) {
                shooter.runShooter();
            } else {
                shooter.stopShooter();
            }

            if (gamepad1.x)  {
                shooter.ReverseShooter();
            }

            if (gamepad1.y) {
                intake.intake();
            } else if (gamepad1.x) {
                intake.reverse();
            } else {
                intake.stop();
            }

            if (gamepad1.dpad_down) {
                linkage.down();
            } else if (gamepad1.dpad_up) {
                linkage.rest();
            }
        }
    }
}
