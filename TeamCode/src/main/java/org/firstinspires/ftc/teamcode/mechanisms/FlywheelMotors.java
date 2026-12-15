package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
public class FlywheelMotors {
    private DcMotorEx nectar_motor, pollen_motor; //Flywheel motors
    //Nectar motor
    /**
     * kS = Minimum percent output required to overcome static friction and start moving
     * kV = Percent output required per RPM to maintain a constant target speed (~1 / max RPM)
     * kP = Proportional gain, additional percent output applied per RPM of velocity error
     */
    private final double kS = 0.000, kV = 0.000167, kP = 0.000032;
    //Pollen motor
    private final double kS1 = 0.000, kV1 = 0.000167, kP1 = 0.000022;
    //68
    double encoderCPM = 28;



    public void init(HardwareMap hwMap) {
        //--------------SHOOTER---------------//
        nectar_motor = hwMap.get(DcMotorEx.class, "nectar_motor");
        pollen_motor = hwMap.get(DcMotorEx.class, "pollen_motor");

        //Setting motors to float to gradually come to a stop rather than suddenly
        nectar_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        pollen_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        //Setting motor run modes
        nectar_motor.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        pollen_motor.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);

        //Setting motor directions
        nectar_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        pollen_motor.setDirection(DcMotorSimple.Direction.FORWARD);
    }
    //----------SET MOTOR POWER----------//
    public void setNectarMotorPower(double power) { nectar_motor.setPower(power);}
    public void setPollenMotorPower(double power) { pollen_motor.setPower(power);}

    //--------------SET MOTOR RPM-----------------//
    public void setBothMotorsRPM (double targetRPM) {
        //error = targetRPM - currentRPM
        double error = targetRPM - getNectarRPM();
        double error1 = targetRPM - getPollenRPM();

        //feedforward = (velocity gain * target RPM) + static friction gain
        double ff = (kV * targetRPM) + kS;
        double ff1 = (kV1 * targetRPM) + kS1;

        //feedback = error * proportional gain
        double fb = error * kP;
        double fb1 = error1 * kP1;

        //power = feedforward + feedback
        double power = ff + fb;
        double power1 = ff1 + fb1;

        setNectarMotorPower(power);
        setPollenMotorPower(power1);
    }
    public void setPollenMotorRPM(double targetRPM) {
        //error = targetRPM - currentRPM
        double error = targetRPM - getPollenRPM();

        //feedforward = (velocity gain * target RPM) + static friction gain
        double ff = (kV1 * targetRPM) + kS1;

        //feedback = error * proportional gain
        double fb = error * kP1;

        //power = feedforward + feedback
        double power = ff + fb;
        setPollenMotorPower(power);
    }
    public void setNectarMotorRPM(double targetRPM) {
        //error = targetRPM - currentRPM
        double error = targetRPM - getNectarRPM();

        //feedforward = (velocity gain * target RPM) + static friction gain
        double ff = (kV * targetRPM) + kS;

        //feedback = error * proportional gain
        double fb = error * kP;

        //power = feedforward + feedback
        double power = ff + fb;
        setNectarMotorPower(power);
    }

    //-------------------------STOP MOTOR--------------------//
    public void stopMotors () {
        nectar_motor.setPower(0);
        pollen_motor.setPower(0);
    }
    public void stopNectarMotor() {
        nectar_motor.setPower(0);
    }
    public void stopPollenMotor() {
        pollen_motor.setPower(0);
    }
    //----------GET MOTOR RPM----------//
    public double getNectarTicksPerSec() {
        return nectar_motor.getVelocity();
    }
    public double getPollenTicksPerSec() {
        return pollen_motor.getVelocity();
    }
    public double getNectarRPM() {
        return ((getNectarTicksPerSec()/encoderCPM) * 60);
    }
    public double getPollenRPM() {
        return ((getPollenTicksPerSec()/encoderCPM) * 60);
    }
}
