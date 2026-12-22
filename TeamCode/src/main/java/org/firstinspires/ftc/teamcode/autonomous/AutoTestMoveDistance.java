package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.mechanisms.ChassisMotors;

@Autonomous
public class AutoTestMoveDistance extends LinearOpMode {
    ChassisMotors motors = new ChassisMotors();

    @Override
    public void runOpMode() {

        motors.init(hardwareMap);
        telemetry.clear();

        waitForStart();

        //OpMode Code
        if (opModeIsActive()) {

            motors.setBrakeMode(DcMotor.ZeroPowerBehavior.BRAKE);

            //Grab More Balls
            motors.moveForwardDistance(0.3, 36, telemetry);
            sleep(1000);
            motors.moveBackwardDistance(0.3, 36, telemetry);
            sleep(1000);
        }
    }

}
