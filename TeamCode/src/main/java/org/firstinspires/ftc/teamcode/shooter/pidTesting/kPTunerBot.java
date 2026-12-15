package org.firstinspires.ftc.teamcode.shooter.pidTesting;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.FlywheelMotors;

@TeleOp
@Disabled

public class kPTunerBot extends OpMode {
    FlywheelMotors flywheel = new FlywheelMotors();
    public static double kV = 0.000157;
    public double kS = 0.068;
    public double kP = 0.000001;
    public double goalRPM = 1200;
    double[] increments = {0.000001, 0.00001, 0.0001, 0.001, 0.01};
    int incrementIdx = 2;

    @Override
    public void init() {
        flywheel.init(hardwareMap);
    }

    @Override
    public void loop() {
        if (gamepad1.dpadRightWasPressed() && incrementIdx < 4) {
            incrementIdx++;
        } else if (gamepad1.dpadLeftWasPressed() && incrementIdx > 0) {
            incrementIdx--;
        }

        if (gamepad1.a) {
            goalRPM = 1500;
        } else if (gamepad1.b) {
            goalRPM = 1200;
        } else if (gamepad1.x) {
            goalRPM = 500;
        }

        double currentIdx = increments[incrementIdx];

        if (gamepad1.dpadUpWasPressed()) {
            kP += currentIdx;
        }
        if (gamepad1.dpadDownWasPressed()) {
            kP -= currentIdx;
        }

        double feedForward = (kV * goalRPM) + kS;
        double error = goalRPM - flywheel.getPollenRPM();
        double feedBack = error * kP;

        flywheel.setPollenMotorPower(feedForward + feedBack);

        telemetry.addData("Step", "%.6f", currentIdx);
        telemetry.addData("kP", "%.6f", kP);
        telemetry.addData("RPM", flywheel.getPollenRPM());
        telemetry.addData("Ticks per Sec", flywheel.getPollenTicksPerSec());

    }
}


