// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import com.ctre.phoenix.motorcontrol.can.WPI_TalonSRX;
import com.ctre.phoenix6.controls.Follower;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;

/**
 * The methods in this class are called automatically corresponding to each mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends TimedRobot {
    private Command m_autonomousCommand;

    private final RobotContainer m_robotContainer;

    private static final int DRIVE_LEFT_LEADER = 4;
    private static final int DRIVE_RIGHT_LEADER = 1;
    private static final int DRIVE_LEFT_FOLLOWER = 3;
    private static final int DRIVE_RIGHT_FOLLOWER = 2;
    private static final int FEEDER = 5;
    private static final int HOPPER = 6;

    private static final int R1 = 6;
    private static final int R2 = 3;
    private static final int L1 = 5;
    private static final int L2 = 2;

    private static final int LEFT_STICK_X_AXIS = 0;
    private static final int LEFT_STICK_Y_AXIS = 1;
    private static final int RIGHT_STICK_X_AXIS = 4;
    private static final int RIGHT_STICK_Y_AXIS = 5;


    private final WPI_TalonSRX leftLeader = new WPI_TalonSRX(DRIVE_LEFT_LEADER);
    private final WPI_TalonSRX rightLeader = new WPI_TalonSRX(DRIVE_RIGHT_LEADER);
    private final WPI_TalonSRX leftFollower = new WPI_TalonSRX(DRIVE_LEFT_FOLLOWER);
    private final WPI_TalonSRX rightFollower = new WPI_TalonSRX(DRIVE_RIGHT_FOLLOWER);
    private final WPI_TalonSRX feeder = new WPI_TalonSRX(FEEDER);
    private final WPI_TalonSRX hopper = new WPI_TalonSRX(HOPPER);

    private final Joystick driver = new Joystick(0);


    private final DifferentialDrive diffDrive;

    /**
     * This function is run when the robot is first started up and should be used for any
     * initialization code.
     */
    public Robot() {
        // Instantiate our RobotContainer.  This will perform all our button bindings, and put our
        // autonomous chooser on the dashboard.
        m_robotContainer = new RobotContainer();
        leftFollower.follow(leftLeader);
        rightFollower.follow(rightLeader);
        diffDrive = new DifferentialDrive(leftLeader, rightLeader);
    }

    /**
     * This function is called every 20 ms, no matter the mode. Use this for items like diagnostics
     * that you want ran during disabled, autonomous, teleoperated and test.
     *
     * <p>This runs after the mode specific periodic functions, but before LiveWindow and
     * SmartDashboard integrated updating.
     */
    @Override
    public void robotPeriodic() {
        // Runs the Scheduler.  This is responsible for polling buttons, adding newly-scheduled
        // commands, running already-scheduled commands, removing finished or interrupted commands,
        // and running subsystem periodic() methods.  This must be called from the robot's periodic
        // block in order for anything in the Command-based framework to work.
        CommandScheduler.getInstance().run();
    }

    /** This function is called once each time the robot enters Disabled mode. */
    @Override
    public void disabledInit() {
    }

    @Override
    public void disabledPeriodic() {
    }

    /** This autonomous runs the autonomous command selected by your {@link RobotContainer} class. */
    @Override
    public void autonomousInit() {
        m_autonomousCommand = m_robotContainer.getAutonomousCommand();

        // schedule the autonomous command (example)
        if (m_autonomousCommand != null) {
            CommandScheduler.getInstance().schedule(m_autonomousCommand);
        }
    }

    /** This function is called periodically during autonomous. */
    @Override
    public void autonomousPeriodic() {
    }

    @Override
    public void teleopInit() {
        // This makes sure that the autonomous stops running when
        // teleop starts running. If you want the autonomous to
        // continue until interrupted by another command, remove
        // this line or comment it out.
        if (m_autonomousCommand != null) {
            m_autonomousCommand.cancel();
        }

        rightLeader.setInverted(true);
        rightFollower.setInverted(true);

    }

    /** This function is called periodically during operator control. */
    @Override
    public void teleopPeriodic() {

        // TODO: EXTRACT THIS TO A METHOD WITH A HELPFUL NAME (instead of this cryptic MathUtil.applyDeadband stuff)
        //
        diffDrive.arcadeDrive(-MathUtil.applyDeadband(driver.getRawAxis(LEFT_STICK_Y_AXIS), .05), -MathUtil.applyDeadband(driver.getRawAxis(RIGHT_STICK_X_AXIS), .05));
        if (getL2() > 0.5) {
            hopper.set(-1);
        } else if (getL1()) {
            hopper.set(1);
        } else {
            hopper.set(0);
        }
        if (getR2() > 0.5) {
            feeder.set(1);
        } else if (getR1()) {
            feeder.set(0.7);
        } else {
            feeder.set(0);
        }
    }

    @Override
    public void testInit() {
        // Cancels all running commands at the start of test mode.
        CommandScheduler.getInstance().cancelAll();
    }

    /** This function is called periodically during test mode. */
    @Override
    public void testPeriodic() {
    }

    /** This function is called once when the robot is first started up. */
    @Override
    public void simulationInit() {
    }

    /** This function is called periodically whilst in simulation. */
    @Override
    public void simulationPeriodic() {
    }

    // UTIL METHODS
    // ==================================================

    private boolean getR1() {
        return driver.getRawButton(R1);
    }

    private double getR2() {
        return driver.getRawAxis(R2);
    }

    private boolean getL1() {
        return driver.getRawButton(L1);
    }

    private double getL2() {
        return driver.getRawAxis(L2);
    }

}
