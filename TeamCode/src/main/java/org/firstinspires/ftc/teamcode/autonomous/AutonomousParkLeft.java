package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.ChassisMotors;

public class AutonomousParkLeft extends LinearOpMode {


    ChassisMotors motors = new ChassisMotors();
    @Override
    public void runOpMode() {
        motors.init(hardwareMap);

        waitForStart();

        if (opModeIsActive()) {
            motors.stopAllMotors();


            motors.moveBackward(0.2);
            sleep(2000);
            motors.stopAllMotors();
            motors.turnLeft(0.45, 90);
            sleep(500);
            motors.stopAllMotors();
            motors.moveBackward(0.2);
            sleep(4500);
            motors.stopAllMotors();
            telemetry.clear();
            telemetry.addData("Left Front Motor Forward Cm", motors.getFrontLeftInTravelled()*2.54);
            telemetry.addData("Right Front Motor Forward Cm", motors.getFrontRightInTravelled()*2.54);
            telemetry.addData("Left Back Motor Forward Cm", motors.getBackLeftInTravelled()*2.54);
            telemetry.addData("Right Back Motor Forward Cm", motors.getBackRightInTravelled()*2.54);
            telemetry.update();
        }
    }
}
