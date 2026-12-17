package org.firstinspires.ftc.teamcode.autonomous;


import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.mechanisms.ChassisMotors;
import org.firstinspires.ftc.teamcode.mechanisms.FlywheelMotors;
import org.firstinspires.ftc.teamcode.mechanisms.IntakeMotors;
import org.firstinspires.ftc.teamcode.mechanisms.Servos;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;

@Autonomous(name = "BIOBUZZ AprilTag 3-Ball Auto", group = "Autonomous")
public class AutonomousAprilTag extends LinearOpMode {

    // Hardware mechanism instances
    private ChassisMotors chassis;
    private AprilTags aprilTags;
    private FlywheelMotors flywheel;
    private IntakeMotors intake;
    private Servos servos;

    // Tunable constants for your robot & BIOBUZZ scoring setup
    private static final double DRIVE_SPEED = 0.50;
    private static final double STRAFE_SPEED = 0.45;
    private static final double ALIGN_TURN_SPEED = 0.22;
    private static final double YAW_TOLERANCE_DEG = 2.0;
    private static final double ALIGN_TIMEOUT_SEC = 2.5;

    // Flywheel & 3-ball shooting constants (tune to your shooter geometry & ball weight)
    private static final double SHOOTER_TARGET_RPM = 3200.0;
    private static final double SPINUP_TIME_SEC = 1.0;
    private static final double INTAKE_FEED_POWER = 0.85;
    private static final double PER_BALL_FEED_SEC = 0.55;
    private static final double POST_SHOT_DELAY_SEC = 0.25;

    // Hardcoded path distances (inches) - adjust to your starting tile & target distance
    private static final double DRIVE_TO_SHOOT_ZONE_IN = 24.0;
    private static final double STRAFE_ADJUST_IN = 0.0;
    private static final double BACKUP_CLEAR_IN = 12.0;

    @Override
    public void runOpMode() {
        chassis = new ChassisMotors();
        flywheel = new FlywheelMotors();
        intake = new IntakeMotors();
        servos = new Servos();
        aprilTags = new AprilTags(hardwareMap, "Webcam 1");

        chassis.init(hardwareMap);
        flywheel.init(hardwareMap);
        intake.init(hardwareMap);
        servos.init(hardwareMap);
        servos.closeGate();

        // Zero IMU yaw at start
        chassis.imu.resetYaw();

        telemetry.addData("Status", "Initialized - 3.94in Wheels, AprilTag Ready");
        telemetry.update();

        waitForStart();

        if (!opModeIsActive() || isStopRequested()) {
            cleanup();
            return;
        }

        // 1. Hardcoded drive to shooting position
        if (DRIVE_TO_SHOOT_ZONE_IN > 0) {
            chassis.moveForwardDistance(DRIVE_SPEED, DRIVE_TO_SHOOT_ZONE_IN, telemetry);
        }
        if (STRAFE_ADJUST_IN > 0) {
            chassis.strafeRight(this, STRAFE_SPEED, estimateStrafeSeconds(STRAFE_ADJUST_IN));
        } else if (STRAFE_ADJUST_IN < 0) {
            chassis.strafeLeft(this, STRAFE_SPEED, estimateStrafeSeconds(Math.abs(STRAFE_ADJUST_IN)));
        }

        // 2. AprilTag cluster detection & yaw alignment
        alignToAprilTagCluster();

        // Pause camera streaming while shooting to save CPU
        aprilTags.stopStreaming();

        // 3. Spin up flywheel & shoot 3 balls
        shootThreeBalls();

        // 4. Hardcoded clear/park move after shooting
        if (BACKUP_CLEAR_IN > 0 && opModeIsActive()) {
            chassis.moveBackwardDistance(DRIVE_SPEED, BACKUP_CLEAR_IN, telemetry);
        }

        cleanup();
    }

    private void alignToAprilTagCluster() {
        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        while (opModeIsActive() && !isStopRequested() && timer.seconds() < ALIGN_TIMEOUT_SEC) {
            AprilTagClusterDetection cluster = aprilTags.getFirstCluster();

            if (cluster != null && cluster.ftcPose != null) {
                double yaw = cluster.ftcPose.yaw; // Positive/negative angle relative to camera center
                double rangeCm = cluster.ftcPose.range;
                double roll = cluster.ftcPose.roll;

                telemetry.addData("Cluster", cluster.metadata != null ? cluster.metadata.name : "Detected");
                telemetry.addData("Yaw (deg)", "%.2f", yaw);
                telemetry.addData("Range (cm)", "%.1f", rangeCm);
                telemetry.addData("Roll (deg)", "%.1f", roll);
                telemetry.update();

                if (Math.abs(yaw) <= YAW_TOLERANCE_DEG) {
                    chassis.stopAllMotors();
                    return;
                }

                // Turn toward the cluster center
                if (yaw > 0) {
                    chassis.setAllMotors(ALIGN_TURN_SPEED, -ALIGN_TURN_SPEED, -ALIGN_TURN_SPEED, ALIGN_TURN_SPEED);
                } else {
                    chassis.setAllMotors(-ALIGN_TURN_SPEED, ALIGN_TURN_SPEED, ALIGN_TURN_SPEED, -ALIGN_TURN_SPEED);
                }
            } else {
                chassis.stopAllMotors();
                telemetry.addData("AprilTag", "No cluster in view - holding position");
                telemetry.update();
            }
        }

        chassis.stopAllMotors();
    }

    private void shootThreeBalls() {
        servos.openGate();
        intake.intakeDirForward();

        // Spin up flywheel before feeding first ball
        spinFlywheelForDuration(SPINUP_TIME_SEC);

        // Feed 3 balls sequentially
        for (int ball = 1; ball <= 3 && opModeIsActive() && !isStopRequested(); ball++) {
            telemetry.addData("Shooting", "Ball %d of 3", ball);
            telemetry.update();

            intake.setIntakeMotorPower(INTAKE_FEED_POWER);
            spinFlywheelForDuration(PER_BALL_FEED_SEC);

            intake.setIntakeMotorPower(0.0);
            spinFlywheelForDuration(POST_SHOT_DELAY_SEC);
        }

        // Stop intake and flywheel, close gate
        intake.stopIntakeMotor();
        flywheel.stopMotors();
        servos.closeGate();
    }

    private void spinFlywheelForDuration(double seconds) {
        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        while (opModeIsActive() && !isStopRequested() && timer.seconds() < seconds) {
            flywheel.setBothMotorsRPM(SHOOTER_TARGET_RPM);
            telemetry.addData("Top RPM", "%.0f / %.0f", flywheel.getNectarRPM(), SHOOTER_TARGET_RPM);
            telemetry.addData("Bot RPM", "%.0f / %.0f", flywheel.getPollenRPM(), SHOOTER_TARGET_RPM);
            telemetry.update();
        }
    }

    private double estimateStrafeSeconds(double inches) {
        // Rough open-loop estimate for strafing; tune on your field tiles
        double approxInchesPerSec = 18.0 * (STRAFE_SPEED / 0.45);
        return inches / approxInchesPerSec;
    }

    private void cleanup() {
        chassis.stopAllMotors();
        intake.stopIntakeMotor();
        flywheel.stopMotors();
        servos.closeGate();
        aprilTags.close();
    }
}
