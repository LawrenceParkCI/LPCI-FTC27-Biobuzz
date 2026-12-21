package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
public class FlywheelMotors {

    //Flywheel motors
    private DcMotorEx nectar_motor, pollen_motor;

    // Motor constants
    public static final double MAX_SHOOTER_RPM = 5000;
    // FIXME this variable should be named CPR (counts per revolution),
    //  not CPM (counts per minute).
    static final double ENCODER_CPM = 28;
    /*
     * PID constants.
     * K_FF = Feed forward constant - motor power required to achieve a desired speed
     *        without any feedback
     * K_P  = Proportional gain, additional percent output applied per RPM of velocity error
     */
    // Feed forward constant
    // 95% of the output should be around 5000 rpm with a full battery.
    private static final double K_FF = 0.95 / MAX_SHOOTER_RPM;
    // Proportional gain based on tuning using the KpTunerPollen class
    private static final double K_P = 0.001;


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
        pollen_motor.setDirection(DcMotorSimple.Direction.REVERSE);
    }
    //----------SET MOTOR POWER----------//
    public void setNectarMotorPower(double power) { nectar_motor.setPower(power);}
    public void setPollenMotorPower(double power) { pollen_motor.setPower(power);}

    //--------------SET MOTOR RPM-----------------//
    public void setBothMotorsRPM (double targetRPM) {
        // FIXME: Call the individual routines... setPollenMotorRPM(targetRPM)...
        //error = targetRPM - currentRPM
//        double error = targetRPM - getNectarRPM();
//        double error1 = targetRPM - getPollenRPM();
//
//        //feedforward = (velocity gain * target RPM) + static friction gain
//        double ff = (kV * targetRPM) + kS;
//        double ff1 = (kV1 * targetRPM) + kS1;
//
//        //feedback = error * proportional gain
//        double fb = error * kP;
//        double fb1 = error1 * kP1;
//
//        //power = feedforward + feedback
//        double power = ff + fb;
//        double power1 = ff1 + fb1;
//
//        setNectarMotorPower(power);
//        setPollenMotorPower(power1);
    }
    public void setPollenMotorRPM(double targetRPM) {

        // FIXME: limit the target RPM to the max controllable range
        //  +/- MAX_SHOOTER_RPM
        // TODO: write a calcPidOutput routine that calculates
        //  the PID output.  When the setpoint is zero, the
        //  PID should be disabled so the shooter coasts to
        //  a stop.

        //error = targetRPM - currentRPM
        double error = targetRPM - getPollenRPM();

        //feedforward = targetVelocity output without PID.
        double ff = targetRPM * K_FF;

        //feedback = error * proportional gain
        double fb = error * K_P;

        //power = feedforward + feedback
        double power = ff + fb;
        setPollenMotorPower(power);
    }
    public void setNectarMotorRPM(double targetRPM) {
        //error = targetRPM - currentRPM
        double error = targetRPM - getNectarRPM();

        //feedforward = targetVelocity output without PID.
        double ff = targetRPM * K_FF;

        //feedback = error * proportional gain
        double fb = error * K_P;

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
        return Math.round((getNectarTicksPerSec()/ ENCODER_CPM) * 60);
    }
    public double getPollenRPM() {
        return Math.round((getPollenTicksPerSec()/ ENCODER_CPM) * 60);
    }
}
