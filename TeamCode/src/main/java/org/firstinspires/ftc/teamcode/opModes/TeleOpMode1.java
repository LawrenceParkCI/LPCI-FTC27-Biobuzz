package org.firstinspires.ftc.teamcode.opModes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.mechanisms.ChassisMotors;
import org.firstinspires.ftc.teamcode.mechanisms.FlywheelMotors;
import org.firstinspires.ftc.teamcode.mechanisms.IntakeMotors;
import org.firstinspires.ftc.teamcode.mechanisms.Servos;

@TeleOp(name = "TeleOpMode1", group = "TeleOp")
public class TeleOpMode1 extends OpMode {

    // Mechanisms
    ChassisMotors chassisMotors = new ChassisMotors();
    IntakeMotors intakeMotors = new IntakeMotors();
    FlywheelMotors flywheelMotors = new FlywheelMotors();
    Servos servos = new Servos();

    // Drive mode: false = normal front, true = reversed front
    private boolean reversedDrive = false;
    private boolean lastToggleButton = false;

    @Override
    public void init() {
        chassisMotors.init(hardwareMap);
        intakeMotors.init(hardwareMap);
        flywheelMotors.init(hardwareMap);
        servos.init(hardwareMap);

        telemetry.addData("Status", "Initialized");
    }

    @Override
    public void loop() {
        // -------------- INTAKE --------------- //
        //intake balls
        if (gamepad2.left_bumper) {
            intakeMotors.intakeDirForward();
            intakeMotors.setIntakeMotorPower(0.6);
        //reverse intake
        } else if (gamepad2.right_bumper) {
            intakeMotors.stopIntakeMotor();
            intakeMotors.intakeDirReverse();
            intakeMotors.setIntakeMotorPower(0.6);
        //stop intake
        } else if (gamepad2.left_trigger > 0.1) {
            intakeMotors.stopIntakeMotor();
        }



        // ------------- SHOOTERS ----------- //
        double nectarGoalRPM = 3000;
        double pollenGoalRPM = 3000;

        double idleGoal = 1000;

        //pollen motor
        if (gamepad2.a && !gamepad2.start) {
            flywheelMotors.setPollenMotorRPM(pollenGoalRPM);
        }else if (gamepad2.b && !gamepad2.start){
            flywheelMotors.setNectarMotorRPM(nectarGoalRPM);
        }else if (gamepad2.x) {
            flywheelMotors.stopPollenMotor();
            flywheelMotors.stopNectarMotor();
        }

        //idling
        if (gamepad2.dpad_left) {
            flywheelMotors.setBothMotorsRPM(idleGoal);
        } else if (gamepad2.dpad_right) {
            flywheelMotors.stopMotors();
        }



        // -------------- GATE --------------- //
        if (gamepad2.dpad_up) {
            servos.openGate();
        } else if (gamepad2.dpad_down) {
            servos.closeGate();
        }


        
        // ------------- DRIVE ----------- //
        //toggle drive mode on each press of left bumper (flips once per press)
        boolean toggleButton = gamepad1.left_bumper;
        if (toggleButton && !lastToggleButton) {
            reversedDrive = !reversedDrive;
        }
        lastToggleButton = toggleButton;
        //joystick inputs to direction
        double y = -gamepad1.left_stick_y;
        double x = gamepad1.left_stick_x;
        double rx = gamepad1.right_stick_x;

        // TODO: consider adding scaled radial deadbanding for (x, y).
        // TODO: strafing (x-axis) is slower than forward and back.
        //  Maybe apply a boost to the strafing value to allow the robot to strafe
        //  better on diagonals (before the deadbanding).
        //  The boost would be based on the measured relative forward/strafe speeds.

        //swap the front (forward/back and strafe flip, turning stays the same)
        if (reversedDrive) {
            y = -y;
            x = -x;
        }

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

        // Set the motors to the calculated power
        // TODO setXXMotor is ambiguous, rename to setXXMotorPower
        //  in order to differentiate from methods that set the speed.
        //  maybe also pass all values at once (fl, fr, bl, br)?
        chassisMotors.setFrontLeftMotor(frontLeftPower);
        chassisMotors.setFrontRightMotor(frontRightPower);
        chassisMotors.setBackRightMotor(backRightPower);
        chassisMotors.setBackLeftMotor(backLeftPower);

        // Post Telemetry
        telemetry.clearAll();
        telemetry.addData("Status", "Running");
        telemetry.addData("Drive Mode", reversedDrive ? "REVERSED" : "NORMAL");

        // TODO: Rounding the values allows the dashboard to be
        //  more human-readable. Can you build a better rounding routine?
        telemetry.addData("Front left motor:", round(chassisMotors.getFrontLeftRPM(), 1) + "  power:" + round(frontLeftPower, 2));
        telemetry.addData("Front right motor:", round(chassisMotors.getFrontRightRPM(), 1) + "  power:" + round(frontRightPower, 2));
        telemetry.addData("Back left motor:", round(chassisMotors.getBackLefRPM(),1)  + "  power:" + round(backLeftPower,2));
        telemetry.addData("Back right motor:", round(chassisMotors.getBackRightRPM(),1) + "  power:" + round(backRightPower, 2));

        // TODO: added the ticks to debug distance settings, these could
        //  be removed from the dashboard later.
        telemetry.addData("Front left  motor ticks", chassisMotors.getFrontLeftTicks());
        telemetry.addData("Front right motor ticks", chassisMotors.getFrontRightTicks());
        telemetry.addData("Back  left  motor ticks", chassisMotors.getBackLeftTicks());
        telemetry.addData("Back  right motor ticks", chassisMotors.getBackRightTicks());

        telemetry.addData("nectar rpm:", flywheelMotors.getNectarRPM());
        telemetry.addData("pollen rpm:", flywheelMotors.getPollenRPM());
        telemetry.update();
    }

    private double round (double value, int decimals) {

        if (decimals == 2) {
            return Math.round(value * 100.0) / 100.0;
        }

         return Math.round(value * 10.0) /10.0;
    }
}
