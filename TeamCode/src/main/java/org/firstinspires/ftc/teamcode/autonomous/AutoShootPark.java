package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.ChassisMotors;
import org.firstinspires.ftc.teamcode.mechanisms.FlywheelMotors;
import org.firstinspires.ftc.teamcode.mechanisms.IntakeMotors;
import org.firstinspires.ftc.teamcode.mechanisms.Servos;

@Autonomous
public class AutoShootPark extends LinearOpMode {
    ChassisMotors motors = new ChassisMotors();
    FlywheelMotors flyWheels = new FlywheelMotors();
    Servos servos = new Servos();
    IntakeMotors intake = new IntakeMotors();

    @Override
    public void runOpMode() {

        motors.init(hardwareMap);
        flyWheels.init(hardwareMap);
        servos.init(hardwareMap);
        intake.init(hardwareMap);
        telemetry.clear();

        double circumference = Math.PI * 3.7;
        double rotations = 1/circumference;
        int encoderTarget = (int)(rotations*460.8);

        //RPM FOR SHOOTER
        double nectarGoalRPM = 3000;
        double pollenGoalRPM = 2120;

        long startDelay = 1000;
        servos.closeGate();
        waitForStart();

        //OpMode Code
        if (opModeIsActive()) {
            servos.closeGate();
            //Shoot
            flyWheels.setBotMotorRPM(pollenGoalRPM);
            flyWheels.setTopMotorRPM(nectarGoalRPM);
            sleep(startDelay);
            servos.openGate();

            sleep(3000);
            flyWheels.stopMotors();

            //Grab More Balls
            motors.moveBackwardDistance(0.3, 1, telemetry);
            sleep(1000);
//            motors.turnLeft(0.6, 180);
//            sleep(1000);
//            intake.intakeDirForward();
//            intake.setIntakeMotorPower(0.6);
//            sleep(1000);
//            motors.moveForwardDistance(0.3, 2, telemetry);
//            sleep(1000);
//            motors.stopAllMotors();
//            sleep(2000);
//            intake.setIntakeMotorPower(0);

            //Park
            motors.turnLeft(0.5, 90);
            sleep(1000);
            motors.moveForwardDistance(0.3, 3, telemetry);
            sleep(1000);
            motors.turnRight(0.5, 90);
            sleep(1000);
            motors.moveForwardDistance(0.3, 4, telemetry);
            sleep(1000);
            motors.turnLeft(0.5, 90);
            sleep(1000);
            motors.moveForwardDistance(0.3, 2, telemetry);
            telemetry.clear();
            telemetry.addData("Target: ", encoderTarget);
            telemetry.addData("Left Front Motor Forward Cm", motors.getFrontLeftInTravelled()*2.54);
            telemetry.addData("Right Front Motor Forward Cm", motors.getFrontRightInTravelled()*2.54);
            telemetry.addData("Left Back Motor Forward Cm", motors.getBackLeftInTravelled()*2.54);
            telemetry.addData("Right Back Motor Forward Cm", motors.getBackRightInTravelled()*2.54);
            telemetry.update();
        }
    }

}
