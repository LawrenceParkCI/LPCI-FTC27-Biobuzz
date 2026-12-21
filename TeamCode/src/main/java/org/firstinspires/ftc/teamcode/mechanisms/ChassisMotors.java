package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;


public class ChassisMotors {
    private DcMotorEx front_right_motor, front_left_motor, back_right_motor, back_left_motor; //Chassis motors
    // FIXME: variable should be named (counts per revolution) as in encoderCPR
    //  versus CPM (counts per minute)
    // FIXME: constants in Java are upper case and static using '_' as the word separator
    //  static double ENCODER_CPR = 460.85;
    double encoderCPM = 460.8;
    double startTicks = 0.0;
    public double wheelSize = 3.7; //in
    public static final double MAX_RPM = 300;
    private final PIDFController[] wheelPIDs = {
            new PIDFController(0), new PIDFController(0), new PIDFController(0), new PIDFController(0)
    };
    private final double[] kS = {0.011, 0.036, 0.011, 0.011};
    private final double[] kV = {0.003042, 0.003, 0.003040, 0.003050};
    private final double[] kP = {0, 0, 0, 0};
    private final double[] kI = {0, 0, 0, 0};
    private final double[] kD = {0, 0, 0, 0};

    private DcMotorEx[] wheels; // 0 = FL, 1 = FR, 2 = BL, 3 = BR
    public IMU imu;
    public double headingOffset = 0;

    public static double MAX_ROTATION_PCT = .5;

    public void init(HardwareMap hwMap) {
        //---------------CHASSIS---------------//
        front_right_motor = hwMap.get(DcMotorEx.class, "front_right_motor");
        front_left_motor = hwMap.get(DcMotorEx.class, "front_left_motor");
        back_right_motor = hwMap.get(DcMotorEx.class, "back_right_motor");
        back_left_motor = hwMap.get(DcMotorEx.class, "back_left_motor");

        // Set the motor directions for the left and right side.
        // One side is reversed because the motors are mounted in opposite
        // orientations on the two sides (pointing away from the center
        // of the robot).
        front_right_motor.setDirection(DcMotorSimple.Direction.REVERSE);
        back_right_motor.setDirection(DcMotorSimple.Direction.REVERSE);

        front_left_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        back_left_motor.setDirection(DcMotorSimple.Direction.FORWARD);

        //------------for my tuning method----------//
        wheels = new DcMotorEx[]{front_left_motor, front_right_motor, back_left_motor, back_right_motor};
        for (DcMotorEx m : wheels) {
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        setBrakeMode(DcMotor.ZeroPowerBehavior.FLOAT);

        //--------------IMU-----------------//2
        imu = hwMap.get(IMU.class, "imu");

        //Direction of the control hub
        RevHubOrientationOnRobot orient = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP
        );
        imu.initialize(new IMU.Parameters(orient));
    }

    public void setBrakeMode(DcMotor.ZeroPowerBehavior mode) {
        for (DcMotorEx m: wheels) {
            m.setZeroPowerBehavior(mode);
        }
    }

    //----------SET CHASSIS POWER------------//
    public void setFrontRightMotor(double power) {
        front_right_motor.setPower(power);
    }

    public void setFrontLeftMotor(double power) {
        front_left_motor.setPower(power);
    }

    public void setBackRightMotor(double power) {
        back_right_motor.setPower(power);
    }

    public void setBackLeftMotor(double power) {
        back_left_motor.setPower(power);
    }

    public void stopAllMotors() {
        setBackLeftMotor(0);
        setFrontLeftMotor(0);
        setFrontRightMotor(0);
        setBackRightMotor(0);
    }

    // FIXME: This routine sets the power, not the speed.
    //  Setting the speed necessarily requires a PID.
    public void setAllMotors(double backLeftSpeed, double frontLeftSpeed, double backRightSpeed, double frontRightSpeed) {
        setBackLeftMotor(backLeftSpeed);
        setFrontLeftMotor(frontLeftSpeed);

        setBackRightMotor(backRightSpeed);
        setFrontRightMotor(frontRightSpeed);
    }

    public void setMotorPower(double frontLeftPower, double frontRightPower,
                              double backLeftPower, double backRightPower) {

        setFrontLeftMotor(frontLeftPower);
        setFrontRightMotor(frontRightPower);

        setBackLeftMotor(backLeftPower);
        setBackRightMotor(backRightPower);
    }

    //------- AUTONOMOUS METHODS -------
    public void turnLeft(double turnSpeed, double turnAngle) {
        stopAllMotors();
        imu.resetYaw();
        double currentDegrees = 0;
        while (currentDegrees >= -turnAngle) {
            currentDegrees = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            setAllMotors(-turnSpeed, turnSpeed, turnSpeed, -turnSpeed);
        }

        stopAllMotors();
    }

    public void turnRight(double turnSpeed, double turnAngle) {
        stopAllMotors();
        imu.resetYaw();
        double currentDegrees = 0;
        while (currentDegrees <= turnAngle) {
            currentDegrees = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            setAllMotors(turnSpeed, -turnSpeed, -turnSpeed, turnSpeed);
        }

        stopAllMotors();
    }

    public void setHeading(double heading) {
        headingOffset = 0;
        headingOffset = -getHeading();
    }

    public double getHeading() {
        // The angle is ranged between -360 to +360 degrees
        // the value is negated because the imu returns counter-clockwise as positive.
        return (-imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES) + headingOffset) % 360.0;
    }

    public double getHeadingError(double goalHeading) {

        double error = (goalHeading - getHeading()) % 360;

        // Normalize the error in the +- 180 range.
        if (error < -180) {
            error += 360;
        }

        if (error > 180) {
            error -= 360.0;
        }

        return error;
    }

    public void moveForward(double speed) {
        stopAllMotors();
        setBackRightMotor(speed);
        setBackLeftMotor(speed);

        setFrontRightMotor(speed);
        setFrontLeftMotor(speed);
    }

    public void moveBackward(double speed) {
        stopAllMotors();
        setBackLeftMotor(-speed);
        setBackRightMotor(-speed);

        setFrontLeftMotor(-speed);
        setFrontRightMotor(-speed);
    }

    /**
     * Backwards is towards shooter
     *
     * @param speed
     * @param inches
     * @param telemetry
     */
    public void moveBackwardDistance(double speed, double inches, Telemetry telemetry) {

        back_left_motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        back_right_motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        front_left_motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        front_right_motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);

        double circumference = Math.PI * wheelSize;
        double rotations = -inches / circumference;
        int encoderTarget = (int) (rotations * encoderCPM);

        back_left_motor.setTargetPosition(encoderTarget);
        back_right_motor.setTargetPosition(encoderTarget);
        front_right_motor.setTargetPosition(encoderTarget);
        front_left_motor.setTargetPosition(encoderTarget);

        back_left_motor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        back_right_motor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        front_left_motor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        front_right_motor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);

        moveBackward(speed);

        while (back_left_motor.isBusy() && back_right_motor.isBusy() &&
                front_left_motor.isBusy() && front_right_motor.isBusy()) {
            telemetry.addData("Target: ", encoderTarget);

            //TOFIX why are the current positions positive when driving backwards?
            telemetry.addData("FL", front_left_motor.getCurrentPosition());
            telemetry.addData("FR", front_right_motor.getCurrentPosition());
            telemetry.addData("BL", back_left_motor.getCurrentPosition());
            telemetry.addData("BR", back_right_motor.getCurrentPosition());

            telemetry.update();
        }
        stopAllMotors();
    }

    /**
     * Forward is towards intake
     *
     * @param speed
     * @param inches
     * @param telemetry
     */
    public void moveForwardDistance(double speed, double inches, Telemetry telemetry) {

        back_left_motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        back_right_motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        front_left_motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        front_right_motor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);

        double circumference = Math.PI * wheelSize;
        double rotations = inches / circumference;
        int encoderTarget = (int) (rotations * encoderCPM);

        back_left_motor.setTargetPosition(encoderTarget);
        back_right_motor.setTargetPosition(encoderTarget);
        front_right_motor.setTargetPosition(encoderTarget);
        front_left_motor.setTargetPosition(encoderTarget);

        back_left_motor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        back_right_motor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        front_left_motor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);
        front_right_motor.setMode(DcMotorEx.RunMode.RUN_TO_POSITION);

        moveForward(speed);

        while (back_left_motor.isBusy() || back_right_motor.isBusy() ||
                front_left_motor.isBusy() || front_right_motor.isBusy()) {
            telemetry.addData("FL", front_left_motor.getCurrentPosition());
            telemetry.addData("FR", front_right_motor.getCurrentPosition());
            telemetry.addData("BL", back_left_motor.getCurrentPosition());
            telemetry.addData("BR", back_right_motor.getCurrentPosition());

            telemetry.update();
        }
        stopAllMotors();
    }

    public double getFrontLeftTicksPerSec() {
        return front_left_motor.getVelocity();
    }

    public double getFrontRightTicksPerSec() {
        return front_right_motor.getVelocity();
    }

    public double getBackLeftTicksPerSec() {
        return back_left_motor.getVelocity();
    }

    public double getBackRightTicksPerSec() {
        return back_right_motor.getVelocity();
    }

    public double getFrontLeftTicks() {
        return front_left_motor.getCurrentPosition();
    }

    public double getFrontRightTicks() {
        return front_right_motor.getCurrentPosition();
    }

    public double getBackLeftTicks() {
        return back_left_motor.getCurrentPosition();
    }

    public double getBackRightTicks() {
        return back_right_motor.getCurrentPosition();
    }

    public double getFrontLeftTicksTravelled() {
        return getFrontLeftTicks() - startTicks;
    }

    public double getFrontRightTicksTravelled() {
        return getFrontRightTicks() - startTicks;
    }

    public double getBackLeftTicksTravelled() {
        return getBackLeftTicks() - startTicks;
    }

    public double getBackRightTicksTravelled() {
        return getBackRightTicks() - startTicks;
    }

    public double getFrontLeftInTravelled() {
        return (getFrontLeftTicksTravelled() - startTicks) / encoderCPM * wheelSize;
    }

    public double getFrontRightInTravelled() {
        return (getFrontRightTicksTravelled() - startTicks) / encoderCPM * wheelSize;
    }

    public double getBackLeftInTravelled() {
        return (getBackLeftTicksTravelled() - startTicks) / encoderCPM * wheelSize;
    }

    public double getBackRightInTravelled() {
        return (getBackRightTicksTravelled() - startTicks) / encoderCPM * wheelSize;
    }


    public double getFrontLeftRPM() {
        return ((getFrontLeftTicksPerSec() / encoderCPM) * 60);
    }

    public double getFrontRightRPM() {
        return ((getFrontRightTicksPerSec() / encoderCPM) * 60);
    }

    // FIXME spelling 'Lef'
    public double getBackLefRPM() {
        return ((getBackLeftTicksPerSec() / encoderCPM) * 60);
    }

    public double getBackRightRPM() {
        return ((getBackRightTicksPerSec() / encoderCPM) * 60);
    }

    public double getWheelRPM(int wheel) {
        return (-1 * (getWheelTicksPerSec(wheel) / encoderCPM) * 60);
    }

    public double getWheelTicksPerSec(int wheel) {
        return wheels[wheel].getVelocity();
    }

    public void setWheelPower(int wheel, double power) {
        wheels[wheel].setPower(power);
    }

    public void setWheelRPM(int wheel, double targetRPM) {
        if (Math.abs(targetRPM) < 1.0) {
            wheels[wheel].setPower(0);
            wheelPIDs[wheel].reset();
            return;
        }
        wheelPIDs[wheel].setCoefficients(kP[wheel], kI[wheel], kD[wheel], kV[wheel]);
        double power = wheelPIDs[wheel].calculate(targetRPM, getWheelRPM(wheel))
                + kS[wheel] * Math.signum(targetRPM);
        wheels[wheel].setPower(Math.max(-1.0, Math.min(1.0, power)));
    }

    public void driveVelocity(double fl, double fr, double bl, double br) {
        setWheelRPM(0, fl * MAX_RPM);
        setWheelRPM(1, fr * MAX_RPM);
        setWheelRPM(2, bl * MAX_RPM);
        setWheelRPM(3, br * MAX_RPM);
    }

    public void strafeLeft(double speed) {
        stopAllMotors();
        setFrontLeftMotor(-speed);
        setBackLeftMotor(speed);

        setFrontRightMotor(speed);
        setBackRightMotor(-speed);
    }

    public void strafeRight(double speed) {
        stopAllMotors();
        setFrontLeftMotor(speed);
        setBackLeftMotor(-speed);

        setFrontRightMotor(-speed);
        setBackRightMotor(speed);
    }

    public void strafeLeft(double speed, double seconds) {
        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        while (timer.seconds() < seconds) {
            setFrontLeftMotor(-speed);
            setBackLeftMotor(speed);

            setFrontRightMotor(speed);
            setBackRightMotor(-speed);
        }

        stopAllMotors();
    }

    public void strafeRight(double speed, double seconds) {
        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        while (timer.seconds() < seconds) {
            setFrontLeftMotor(speed);
            setBackLeftMotor(-speed);

            setFrontRightMotor(-speed);
            setBackRightMotor(speed);
        }

        stopAllMotors();
    }

    public void strafeLeft(LinearOpMode opMode, double speed, double seconds) {
        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        while (opMode.opModeIsActive() && timer.seconds() < seconds) {
            setFrontLeftMotor(-speed);
            setBackLeftMotor(speed);
            setFrontRightMotor(speed);
            setBackRightMotor(-speed);
        }

        stopAllMotors();
    }

    public void strafeRight(LinearOpMode opMode, double speed, double seconds) {
        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        while (opMode.opModeIsActive() && timer.seconds() < seconds) {
            setFrontLeftMotor(speed);
            setBackLeftMotor(-speed);
            setFrontRightMotor(-speed);
            setBackRightMotor(speed);
        }

        stopAllMotors();
    }
}