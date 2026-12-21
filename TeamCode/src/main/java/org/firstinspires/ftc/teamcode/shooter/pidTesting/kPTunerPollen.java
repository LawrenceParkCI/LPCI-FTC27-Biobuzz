package org.firstinspires.ftc.teamcode.shooter.pidTesting;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.FlywheelMotors;

@TeleOp
public class kPTunerPollen extends OpMode {
    FlywheelMotors flywheel = new FlywheelMotors();
    private static final double kFf = 0.95 / FlywheelMotors.MAX_SHOOTER_RPM;
    public double kP1 = 0.001;
    public double goalRPM = 1200;
    double []increments = {0.01, 0.001, 0.0001, 0.00001};
    int incrementIdx = 2;

    double minRPM = 0, maxRPM = 0, curMinRPM=0, curMaxRPM=0;
    private static final long REPORTING_PERIOD = 3000000000L;
    private long lastPeriodStart = System.nanoTime();
    private long recoveryStartTime = System.nanoTime();
    boolean recoveryMeasurementFlag = false;
    double recoveryRPM = 0;
    int recoveryTimeMs = 0;



    @Override
    public void init() {
        flywheel.init(hardwareMap);
    }

    @Override
    public void loop() {
        if (gamepad1.dpadRightWasPressed() && incrementIdx < increments.length-1) {
            incrementIdx++;
        } else if (gamepad1.dpadLeftWasPressed() && incrementIdx > 0) {
            incrementIdx--;
        }

        if (gamepad1.a) {
            goalRPM = 2500;
        } else if (gamepad1.b) {
            goalRPM = 2800;
        } else if (gamepad1.y) {
            goalRPM = 3100;
        } else {
            goalRPM = 0;
        }

        double currentIdx = increments[incrementIdx];

        if (gamepad1.dpadUpWasPressed()) {kP1 += currentIdx;}
        if (gamepad1.dpadDownWasPressed()) {kP1 -= currentIdx;}

        double feedForward = goalRPM * kFf;
        double error = goalRPM - flywheel.getPollenRPM();
        double feedBack = error * kP1;

        if (gamepad1.left_bumper) {
            flywheel.setPollenMotorPower(-gamepad1.right_stick_y);
        }
        else {
            flywheel.setPollenMotorPower(feedForward + feedBack);
        }

        telemetry.addData("Step", "%.6f", currentIdx);
        telemetry.addData("kP", "%.6f", kP1);
        telemetry.addData("RPM", flywheel.getPollenRPM());
        telemetry.addData("Ticks per Sec", flywheel.getPollenTicksPerSec());

        // Every three seconds display the min/max rpm

        if (System.nanoTime() - lastPeriodStart > REPORTING_PERIOD) {

            minRPM = curMinRPM;
            maxRPM = curMaxRPM;

            curMinRPM = flywheel.getPollenRPM();
            curMaxRPM = flywheel.getPollenRPM();

            lastPeriodStart = System.nanoTime();
        }
        else {
            curMinRPM = Math.min(curMinRPM, flywheel.getPollenRPM());
            curMaxRPM = Math.max(curMaxRPM, flywheel.getPollenRPM());
        }

        telemetry.addData("Min RPM", minRPM);
        telemetry.addData("Max RPM", maxRPM);

        // Measure the recovery time after a shot.
        // Start the recovery time measurement
        if (!recoveryMeasurementFlag
                && flywheel.getPollenRPM() < minRPM * .9) {
            recoveryMeasurementFlag = true;
            recoveryStartTime = System.nanoTime();
            recoveryRPM = minRPM - 50;
        }

        // Look for the end of the recovery period
        if (recoveryMeasurementFlag
                && flywheel.getPollenRPM() > recoveryRPM) {
            recoveryTimeMs = (int) ((System.nanoTime() - recoveryStartTime) / 1000000L);
            recoveryMeasurementFlag = false;
        }

        telemetry.addData("Recovery (ms)", recoveryTimeMs);
   }
}
