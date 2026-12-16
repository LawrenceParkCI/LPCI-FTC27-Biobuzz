package org.firstinspires.ftc.teamcode.opModes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Encoder Direction Test", group = "Test")
public class EncoderDirectionTest extends OpMode {
    private final String[] names = {"front_left_motor", "front_right_motor", "back_left_motor", "back_right_motor"};
    private final DcMotorEx[] motors = new DcMotorEx[4];

    @Override
    public void init() {
        for (int i = 0; i < 4; i++) {
            motors[i] = hardwareMap.get(DcMotorEx.class, names[i]);
            motors[i].setDirection(DcMotorSimple.Direction.FORWARD); // raw, no reversing
            motors[i].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motors[i].setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
    }

    @Override
    public void loop() {
        // Hold one button = spin one motor at +0.3: X=FL, Y=FR, A=BL, B=BR
        boolean[] pressed = {gamepad1.x, gamepad1.y, gamepad1.a, gamepad1.b};
        for (int i = 0; i < 4; i++) {
            motors[i].setPower(pressed[i] ? 0.3 : 0);
            telemetry.addData(names[i], "pos %d  vel %.0f", motors[i].getCurrentPosition(), motors[i].getVelocity());
        }
        telemetry.addLine("Count should go UP while held.");
        telemetry.update();
    }
}