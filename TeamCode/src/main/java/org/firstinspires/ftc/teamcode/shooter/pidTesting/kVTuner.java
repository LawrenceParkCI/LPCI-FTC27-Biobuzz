package org.firstinspires.ftc.teamcode.shooter.pidTesting;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.FlywheelMotors;

@TeleOp
@Disabled

public class kVTuner extends OpMode {
    FlywheelMotors flywheel = new FlywheelMotors();
    public static double kV1 = 0.000152;
    public double kS1 = 0.097;
    public double goalRPM = 1200;
    double []increments = {0.000001, 0.00001, 0.0001, 0.001, 0.01};
    int incrementIdx = 4;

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

        if (gamepad1.dpadUpWasPressed()) {kV1 += currentIdx;}
        if (gamepad1.dpadDownWasPressed()) {kV1 -= currentIdx;}

        double power = (kV1 * goalRPM) + kS1;
        flywheel.setPollenMotorPower(power);

        telemetry.addData("Step", "%.6f", currentIdx);
        telemetry.addData("kV", "%.6f", kV1);
        telemetry.addData("RPM", flywheel.getPollenRPM());
        telemetry.addData("Ticks per Sec", flywheel.getPollenTicksPerSec());

    }
}
