package org.firstinspires.ftc.teamcode.opModes;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.ChassisMotors;

@TeleOp
public class BasicDriveOpMode extends OpMode {
    ChassisMotors chassisMotors = new ChassisMotors();

    @Override
    public void init() {
        chassisMotors.init(hardwareMap);
    }

    @Override
    public void loop() {
        //joystick inputs to direction
        //FIXME: Apply radial deadbanding
        double y = -gamepad1.left_stick_y;
        double x = gamepad1.left_stick_x;
        double rx = gamepad1.right_stick_x;

        //each motors power relative to joystick position
        double frontLeftPower  = y + x + rx;
        double frontRightPower = y - x - rx;
        double backLeftPower   = y - x + rx;
        double backRightPower  = y + x - rx;

        //normalize value
        double max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));

        if (max > 1.0) {
            frontLeftPower  /= max;
            frontRightPower /= max;
            backLeftPower   /= max;
            backRightPower  /= max;
        }

        //setting it up
        chassisMotors.setFrontLeftMotor(frontLeftPower);
        chassisMotors.setFrontRightMotor(frontRightPower);
        chassisMotors.setBackRightMotor(backRightPower);
        chassisMotors.setBackLeftMotor(backLeftPower);

        //display data on driver hub
        telemetry.addData("Front left motor:", chassisMotors.getFrontLeftRPM());
        telemetry.addData("Front right motor:", chassisMotors.getFrontRightRPM());
        telemetry.addData("Back left motor:", chassisMotors.getBackLefRPM());
        telemetry.addData("Back right motor:", chassisMotors.getBackRightRPM());
    }
}
