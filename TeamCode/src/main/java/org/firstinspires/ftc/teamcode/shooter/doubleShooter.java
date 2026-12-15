package org.firstinspires.ftc.teamcode.shooter;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.FlywheelMotors;
@TeleOp
public class doubleShooter extends OpMode {
    FlywheelMotors flywheel = new FlywheelMotors();

    @Override
    public void init() {
        flywheel.init(hardwareMap);
    }

    @Override
    public void loop() {
        double nectarGoalRPM = 4000;
        double pollenGoalRPM = 4000;

        if (gamepad1.a) {
            flywheel.setPollenMotorRPM(pollenGoalRPM);
        }
        if (gamepad1.b) {

            flywheel.setNectarMotorRPM(nectarGoalRPM);
        }
        if (gamepad1.x) {
            flywheel.stopPollenMotor();
        }
        if (gamepad1.y) {
            flywheel.stopNectarMotor();

            telemetry.addData("Top RPM:", flywheel.getNectarRPM());
            telemetry.addData("Bot RPM:", flywheel.getPollenRPM());
        }
    }
}
