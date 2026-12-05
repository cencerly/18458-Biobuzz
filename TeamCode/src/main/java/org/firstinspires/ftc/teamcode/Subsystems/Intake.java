package org.firstinspires.ftc.teamcode.Subsystems;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Intake {
    public DcMotor intakeRight, intakeLeft;
    Gamepad gamepad;

    double IntakeOn = 1;
    double IntakeReverse = -1;
    double IntakeStop = 0;

    public void init(HardwareMap hardWareMap) {
        intakeRight = hardWareMap.get(DcMotor.class, "intakeRight");
        intakeLeft = hardWareMap.get(DcMotor.class, "intakeLeft");

        intakeLeft.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        intakeRight.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        intakeLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        gamepad = new Gamepad();
    }

    public void intake() {
        intakeRight.setPower(IntakeOn);
        intakeLeft.setPower(IntakeOn);
    }
    public void reverse() {
        intakeRight.setPower(IntakeReverse);
        intakeLeft.setPower(IntakeReverse);
    }

    public void stop() {
        intakeRight.setPower(IntakeStop);
        intakeLeft.setPower(IntakeStop);
    }


    public Command Intaker() {
        return instant(() ->{ intakeRight.setPower(IntakeOn); intakeLeft.setPower(IntakeOn);
        });
    }
}
