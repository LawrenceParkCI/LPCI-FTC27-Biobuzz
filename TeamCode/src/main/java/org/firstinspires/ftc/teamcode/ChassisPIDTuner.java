package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.mechanisms.ChassisMotors;

@TeleOp
public class ChassisPIDTuner extends OpMode {
    // Tuning Modes
    private enum TuningMode {DRIVE, ROTATION};
    private TuningMode tuningMode = TuningMode.DRIVE;
    // Mechanisms
    ChassisMotors chassisMotors = new ChassisMotors();

    private static final double kFf = 0.95 / ChassisMotors.MAX_RPM;
    public double driveKp = 0.000008, rotationKp = 0.015;
    public double goalRPM = 1200, goalHeading = 0;
    double []increments = {0.01, 0.001, 0.0001, 0.00001, .000001};
    int incrementIdx = 2;

    double minFlRPM = 0, maxFlRPM = 0, curMinFlRPM=0, curMaxFlRPM=0;
    double minFrRPM = 0, maxFrRPM = 0, curMinFrRPM=0, curMaxFrRPM=0;
    double minBlRPM = 0, maxBlRPM = 0, curMinBlRPM=0, curMaxBlRPM=0;
    double minBrRPM = 0, maxBrRPM = 0, curMinBrRPM=0, curMaxBrRPM=0;
    private static final long REPORTING_PERIOD = 3000000000L;
    private long lastPeriodStart = System.nanoTime();


    @Override
    public void init() {

        chassisMotors.init(hardwareMap);
        // Set the wheels to brake at zero power when using a PID.
        chassisMotors.setBrakeMode(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public void loop() {

        // reset the gyro if the back button is pressed
        if (gamepad1.backWasPressed()) {
            chassisMotors.setHeading(0);
        }

        // Switch the mode
        if (gamepad1.rightBumperWasPressed()) {
            tuningMode = TuningMode.values()[
                    (tuningMode.ordinal() + 1) % TuningMode.values().length];
        }

        // Determine the step value index
        if (gamepad1.dpadRightWasPressed() && incrementIdx < increments.length-1) {
            incrementIdx++;
        } else if (gamepad1.dpadLeftWasPressed() && incrementIdx > 0) {
            incrementIdx--;
        }
        double currentIdx = increments[incrementIdx];

        // Increment the appropriate gain
        switch (tuningMode) {

            case DRIVE:
                if (gamepad1.dpadUpWasPressed()) {
                    driveKp += currentIdx;
                }
                if (gamepad1.dpadDownWasPressed()) {
                    driveKp -= currentIdx;
                }
                break;

            case ROTATION:
                if (gamepad1.dpadUpWasPressed()) {
                    rotationKp += currentIdx;
                }
                if (gamepad1.dpadDownWasPressed()) {
                    rotationKp -= currentIdx;
                }
                break;
        }

        // Determine the goal (in degrees or speed depending on the mode)
        switch (tuningMode) {

            case DRIVE:
                if (gamepad1.y) {
                    goalRPM = 250;
                } else if (gamepad1.b) {
                    goalRPM = 150;
                } else if (gamepad1.a) {
                    goalRPM = 50;
                } else {
                    goalRPM = 0;
                }
                break;

            case ROTATION:
                if (gamepad1.y) {
                    goalHeading = 0;
                } else if (gamepad1.b) {
                    goalHeading = 90;
                } else if (gamepad1.a) {
                    goalHeading = 180;
                } else if (gamepad1.x) {
                    goalHeading = 270;
                } else {
                    // Goal is the current heading
                    goalHeading = -1;
                }
                break;
        }

        switch (tuningMode) {

            case DRIVE:
                if (gamepad1.left_bumper) {
                    double power = -gamepad1.right_stick_y;
                    if (goalRPM != 0) {
                        power = goalRPM/ChassisMotors.MAX_RPM;
                    }
                    // If open loop, allow the chassis motors to float at zero power
                    chassisMotors.setBrakeMode(DcMotor.ZeroPowerBehavior.FLOAT);
                    chassisMotors.setMotorPower(power, power, power, power);
                }
                else {
                    chassisMotors.setBrakeMode(DcMotor.ZeroPowerBehavior.BRAKE);
                    double fl = calcPidOutput(goalRPM, chassisMotors.getFrontLeftRPM(), driveKp);
                    double fr = calcPidOutput(goalRPM, chassisMotors.getFrontRightRPM(), driveKp);
                    double bl  = calcPidOutput(goalRPM, chassisMotors.getBackLefRPM(), driveKp);
                    double br = calcPidOutput(goalRPM, chassisMotors.getBackRightRPM(), driveKp);

                    chassisMotors.setMotorPower(fl, fr, bl, br);
                }
                break;

            case ROTATION:
                double rotation = 0;
                if (gamepad1.left_bumper) {
                    rotation = gamepad1.left_stick_x;
                }
                else {
                    if (goalHeading >= 0) {
                        rotation = calcRotationPidOutput(goalHeading, rotationKp);
                    }
                }

                // Turn the output rotation pct to an RPM value
                goalRPM = rotation * ChassisMotors.MAX_RPM;

                // Feed the rotation through the drive pids
                // when using a PID, the zero power should be set to brake to
                // eliminate jitter when stopping with the robot on blocks.
                chassisMotors.setBrakeMode(DcMotor.ZeroPowerBehavior.BRAKE);
                double fl = calcPidOutput(goalRPM, chassisMotors.getFrontLeftRPM(), driveKp);
                double fr = calcPidOutput(-goalRPM, chassisMotors.getFrontRightRPM(), driveKp);
                double bl  = calcPidOutput(goalRPM, chassisMotors.getBackLefRPM(), driveKp);
                double br = calcPidOutput(-goalRPM, chassisMotors.getBackRightRPM(), driveKp);

                chassisMotors.setMotorPower(fl, fr, bl, br);
                break;
        }

        telemetry.addData("Tuning mode (right bumper)", tuningMode);

        telemetry.addData("Step          ", "%.6f", currentIdx);
        telemetry.addData("Drive    kP", "%.6f", driveKp);
        telemetry.addData("Rotate kP", "%.6f", rotationKp);

        telemetry.addData("Goal Heading", "%.1f", goalHeading);
        telemetry.addData("Heading", "%.1f", chassisMotors.getHeading());
        telemetry.addData("Goal RPM", goalRPM);
        telemetry.addData("RPM Front",
                Math.round(chassisMotors.getFrontLeftRPM())
                        + " " + Math.round(chassisMotors.getFrontRightRPM()));
        telemetry.addData("RPM Back ",
                Math.round(chassisMotors.getBackLefRPM())
                + " " + Math.round(chassisMotors.getBackRightRPM()));

        // Every three seconds display the min/max rpm

        if (System.nanoTime() - lastPeriodStart > REPORTING_PERIOD) {

            minFlRPM = curMinFlRPM;
            maxFlRPM = curMaxFlRPM;

            curMinFlRPM = chassisMotors.getFrontLeftRPM();
            curMaxFlRPM = curMinFlRPM;

            minFrRPM = curMinFrRPM;
            maxFrRPM = curMaxFrRPM;

            curMinFrRPM = chassisMotors.getFrontRightRPM();
            curMaxFrRPM = curMinFrRPM;

            minBlRPM = curMinBlRPM;
            maxBlRPM = curMaxBlRPM;

            curMinBlRPM = chassisMotors.getBackLefRPM();
            curMaxBlRPM = curMinBlRPM;

            minBrRPM = curMinBrRPM;
            maxBrRPM = curMaxBrRPM;

            curMinBrRPM = chassisMotors.getBackRightRPM();
            curMaxBrRPM = curMinBrRPM;

            lastPeriodStart = System.nanoTime();
        }
        else {
            curMinFlRPM = Math.min(curMinFlRPM, chassisMotors.getFrontLeftRPM());
            curMaxFlRPM = Math.max(curMaxFlRPM, chassisMotors.getFrontLeftRPM());

            curMinFrRPM = Math.min(curMinFrRPM, chassisMotors.getFrontRightRPM());
            curMaxFrRPM = Math.max(curMaxFrRPM, chassisMotors.getFrontRightRPM());

            curMinBlRPM = Math.min(curMinBlRPM, chassisMotors.getBackLefRPM());
            curMaxBlRPM = Math.max(curMaxBlRPM, chassisMotors.getBackLefRPM());

            curMinBrRPM = Math.min(curMinBrRPM, chassisMotors.getBackRightRPM());
            curMaxBrRPM = Math.max(curMaxBrRPM, chassisMotors.getBackRightRPM());
        }

        telemetry.addData("Min RPM Front", Math.round(minFlRPM) + " " + Math.round(minFrRPM));
        telemetry.addData("Min RPM Back ", Math.round(minBlRPM) + " " + Math.round(minBrRPM));

        telemetry.addData("Max RPM Front", Math.round(maxFlRPM) + " " + Math.round(maxFrRPM));
        telemetry.addData("Max RPM Back ", Math.round(maxBlRPM) + " " + Math.round(maxBrRPM));
        }

    private double calcRotationPidOutput(double goalHeading, double rotationKp) {

        double error = chassisMotors.getHeadingError(goalHeading);

        double rotation = error * rotationKp;

        // Limit the rotation to the max rotation output
        rotation = Math.min(Math.abs(rotation), ChassisMotors.MAX_ROTATION_PCT) * Math.signum(rotation);

        return rotation;
    }

    private double calcPidOutput(double goalRPM, double curRPM, double kP) {

        double feedForward = goalRPM * kFf;

        double error = goalRPM - curRPM;

        double feedBack = error * kP;

        double output = feedForward + feedBack;

        // Clamp the output to +/- 1.0
        return Math.min(Math.abs(output), 1.0) * Math.signum(output);
    }
}


