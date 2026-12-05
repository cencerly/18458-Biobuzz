package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.CRServoImplEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;

public class Turret {
    double right = 1 ;
    double left = -1;
    double idle = 0;
    CRServoImplEx rightTurret, leftTurret;

    public void init(HardwareMap hardwareMap) {
        rightTurret = hardwareMap.get(CRServoImplEx.class, "rightTurret");
        leftTurret = hardwareMap.get(CRServoImplEx.class, "leftTurret");

        PwmControl.PwmRange range = new PwmControl.PwmRange(500, 2500);
        leftTurret.setPwmRange(range);
    }

    public void right() {
        rightTurret.setPower(1);
        leftTurret.setPower(1);
    }

    public void left() {
        rightTurret.setPower(-1);
        leftTurret.setPower(-1);
    }

    public void idle() {
        rightTurret.setPower(0);
        leftTurret.setPower(0);
    }
}
