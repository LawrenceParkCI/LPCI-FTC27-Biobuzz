package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanisms.ChassisMotors;
import org.firstinspires.ftc.teamcode.mechanisms.FlywheelMotors;
@com.qualcomm.robotcore.eventloop.opmode.Autonomous
public class RightInstantShootAuto extends LinearOpMode {
    FlywheelMotors flyWheel = new FlywheelMotors();
    ChassisMotors motors = new ChassisMotors();

    @Override
    public void runOpMode() {
        motors.init(hardwareMap);
        flyWheel.init(hardwareMap);
        waitForStart();
        double nectarGoalRPM = 3100;
        double pollenGoalRPM = 2950;

        if (opModeIsActive()) {
            sleep(3000);
            motors.moveBackward(0.2);
            sleep(1000);
            motors.turnLeft(0.5, 90);
            sleep(500);
            motors.moveBackward(0.2);
            sleep(500);
            motors.turnRight(0.5, 90);
            sleep(500);
            motors.stopAllMotors();
            flyWheel.setPollenMotorRPM(pollenGoalRPM);
            flyWheel.setNectarMotorRPM(nectarGoalRPM);
            sleep(7000);
            flyWheel.stopMotors();
            telemetry.clear();
            telemetry.addData("Left Front Motor Forward Cm", motors.getFrontLeftInTravelled()*2.54);
            telemetry.addData("Right Front Motor Forward Cm", motors.getFrontRightInTravelled()*2.54);
            telemetry.addData("Left Back Motor Forward Cm", motors.getBackLeftInTravelled()*2.54);
            telemetry.addData("Right Back Motor Forward Cm", motors.getBackRightInTravelled()*2.54);
            telemetry.update();
        }
    }
}
