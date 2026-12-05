package org.firstinspires.ftc.teamcode.LimeLight;

import com.arcrobotics.ftclib.hardware.ServoEx;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

public class AprilTag {
    CRServo leftTurret, rightTurret;
    Limelight3A limelight;
    double kP = 0.01484;
    double kD = 0.01224;
    double goalX = 0;
    double lastError = 0;
    double angleTolerance = 8;
    private final double MAX_POWER = 1.0;
    private double power = 0;
    private final ElapsedTime timer = new ElapsedTime();

    public void init(HardwareMap hardwareMap) {
        leftTurret = hardwareMap.get(CRServo.class, "leftTurret");
        rightTurret = hardwareMap.get(CRServo.class, "rightTurret");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(1);
    }

    public void setkP(double newkP) {
        kP = newkP;
    }

    public double getkP() {
        return kP;
    }

    public void setkD(double newkD) {
        kD = newkD;
    }

    public double getkD() {
        return kD;
    }

    public void resetTimer() {
        timer.reset();
    }
    public void update() {
        LLResult llResult = limelight.getLatestResult();
        double deltaTime = timer.seconds();
        timer.reset();
        if (llResult == null) {
            leftTurret.setPower(0);
            rightTurret.setPower(0);
            lastError = 0;
            return;
        }

        double error = goalX - llResult.getTx();
        double pTerm = error * kP;

        double dTerm = 0;
        if(deltaTime > 0) {
            dTerm = ((error - lastError) / deltaTime) * kD;
        }

        if(Math.abs(error) < angleTolerance) {
            power = 0;
        } else {
            power = Range.clip(pTerm + dTerm, -MAX_POWER, MAX_POWER);
        }

        leftTurret.setPower(power);
        rightTurret.setPower(power);
        lastError = error;
    }
}