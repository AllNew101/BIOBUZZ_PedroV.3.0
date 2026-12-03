package org.firstinspires.ftc.teamcode.Opmode.System;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Opmode.Calculate.Linear_Interpolation;
import org.firstinspires.ftc.teamcode.Opmode.Config_Tuning;

public class FSM_Shooter_pollen {

    public enum Current_State{Auto_Target,Manual_Target,Stop}

    PID_Shooter PID;
    Current_State current_state;
    DcMotorEx shooter2;
    ElapsedTime time;
    VoltageSensor battery;
    Linear_Interpolation interpolation;

    double stop = 0; // target3
    double power_pid_pollen , power_pid_nectar; // power_shooter
    double target_velo_nectar , target_velo_pollen;
    double mid_pollen = Config_Tuning.FSM_Shooter.mid_pollen; //target1

    public void init (HardwareMap hardwareMap, ElapsedTime elapsedTime){
        shooter2 = hardwareMap.get(DcMotorEx.class,"Shooter2"); // pollen
        shooter2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        battery = hardwareMap.voltageSensor.iterator().next();

        time = elapsedTime;
        PID = new PID_Shooter();
        interpolation = new Linear_Interpolation();
        PID.init(time);
    }
    public void start_teleop() {Config_Tuning.FSM_Shooter.mid_pollen = 1030;}

    public double[] get_info_shooter(){double[] info = {shooter2.getVelocity(),target_velo_pollen}; return info;}
    public Current_State get_state(){return current_state;}

    public void command(Current_State change_state){
        current_state = change_state;
    }

    public void update_state (double[] Dis, double offset_speed){
        mid_pollen = Config_Tuning.FSM_Shooter.mid_pollen; // auto
        switch (current_state){
            case Auto_Target:
//                target_velo_pollen = mid_pollen + offset_speed;
                target_velo_pollen = interpolation.calculate(Dis[0] , offset_speed);
                //// POLLEN ////
                power_pid_pollen = PID.PIDF_Pollen(target_velo_pollen , shooter2.getVelocity(),battery.getVoltage());
                shooter2.setPower(power_pid_pollen);
                break;
            case Manual_Target:
                target_velo_pollen = mid_pollen + offset_speed;
                //// POLLEN ////
                power_pid_pollen = PID.PIDF_Pollen(target_velo_pollen , shooter2.getVelocity(),battery.getVoltage());
                shooter2.setPower(power_pid_pollen);
                break;
            case Stop:
                target_velo_pollen = stop;
                shooter2.setPower(stop);
                break;
        }
    }
}
