package org.firstinspires.ftc.teamcode.Opmode.Teleop;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Opmode.AUTO.Auto_End_Pose;
import org.firstinspires.ftc.teamcode.Opmode.Calculate.Distance;
import org.firstinspires.ftc.teamcode.Opmode.Calculate.lime_light;
import org.firstinspires.ftc.teamcode.Opmode.Config_Tuning;
import org.firstinspires.ftc.teamcode.Opmode.System.FSM_Closer_nectar;
import org.firstinspires.ftc.teamcode.Opmode.System.FSM_Closer_pollen;
import org.firstinspires.ftc.teamcode.Opmode.System.FSM_Intake;

import org.firstinspires.ftc.teamcode.Opmode.System.FSM_Shooter_nectar;
import org.firstinspires.ftc.teamcode.Opmode.System.FSM_Shooter_pollen;
import org.firstinspires.ftc.teamcode.Opmode.System.FSM_Turret;
import org.firstinspires.ftc.teamcode.Opmode.System.TelemetryX;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Config
@TeleOp
public class Drive extends OpMode {
    Follower follower;
    Drawing drawing;
    Distance distance;
    TelemetryX telemetryX;
    TelemetryPacket packet;
    FSM_Shooter_pollen FSM_shooter_pollen;
    FSM_Shooter_nectar FSM_shooter_nectar;
    FSM_Turret FSM_turret;
    FSM_Intake FSM_intake;
    FSM_Closer_pollen FSM_closer_pollen;
    FSM_Closer_nectar FSM_closer_nectar;
    lime_light limelight;
    ElapsedTime time;
    DcMotorEx motorRR;
    DcMotorEx motorRL;
    DcMotorEx motorFR;
    DcMotorEx motorFL;
    Servo flower2;
    Servo RGB;

    public static int debug_key = 0;
    public static double offset_garden = 0;
    public static double offset_human = 0;

    boolean check_cross = true;
    boolean check_intake_in = false;
    boolean check_circle = true;
    boolean check_intake_out = false;
    boolean check_intake_shoot = false;
    boolean check_circle2 = true;
    boolean check_Target_Manual = true;
    boolean check_triggerR = true;
    boolean check_closer_pollen = false;
    boolean check_bumperR = true;
    boolean check_shooter_pollen = false;
    boolean check_triangle2 = true;
    boolean check_shooter_nectar = false;
    boolean check_dpadL2 = true;
    boolean check_dpadR2 = true;
    boolean check_square = true;
    boolean check_turret = false;
    boolean check_bumperR2 = true;
    boolean check_bumperL2 = true;
    boolean check_triggerR2 = true;
    boolean check_triggerL2 = true;
    boolean check_DpadDOWN = true;
    boolean check_DpadUP = true;
    double offset_intake;
    boolean check_square2 = true;
    boolean check_flower = false;
    boolean check_intake_boost = false;
    boolean check_Turret_Red = true;
    boolean check_ps2 = true;
    boolean check_triangle = true;
    boolean check_bumperL = true;

    boolean lock = false;
    boolean check_delay_lock = true;
    double Delay_Macro,previous_time_delay;
    double offset_lock_garden = 0; // red
    double offset_lock_human = 0; // red
    double offset_speed_pollen = 0;

    double[] dis ;

    Boolean Is_driving = false;
    PoseFactory poseFactory = PoseFactory.degrees();
    Command Locking;

    ////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Override
    public void init() {
        time = new ElapsedTime();
        packet = new TelemetryPacket();
        telemetryX = new TelemetryX();
        FSM_shooter_pollen = new FSM_Shooter_pollen();
        FSM_shooter_nectar = new FSM_Shooter_nectar();
        FSM_intake = new FSM_Intake();
        FSM_closer_pollen = new FSM_Closer_pollen();
        FSM_closer_nectar = new FSM_Closer_nectar();
        FSM_turret = new FSM_Turret();
        distance = new Distance();
        limelight = new lime_light();

        motorRR = hardwareMap.get(DcMotorEx.class, "Back_R");
        motorRL = hardwareMap.get(DcMotorEx.class, "Back_L");
        motorFR = hardwareMap.get(DcMotorEx.class, "Front_R");
        motorFL = hardwareMap.get(DcMotorEx.class, "Front_L");
        motorRL.setDirection(DcMotorSimple.Direction.REVERSE);
        motorFL.setDirection(DcMotorSimple.Direction.REVERSE);
        flower2 = hardwareMap.get(Servo.class,"Flower2");
        flower2.setDirection(Servo.Direction.REVERSE);
        RGB = hardwareMap.get(Servo.class,"RGB");

        time.reset();
        time.startTime();
        FSM_shooter_pollen.init(hardwareMap,time);
        FSM_shooter_nectar.init(hardwareMap,time);
        FSM_intake.init(hardwareMap);
        FSM_closer_pollen.init(hardwareMap);
        FSM_closer_nectar.init(hardwareMap);
        FSM_turret.init(hardwareMap,time);
        distance.init(time);
        limelight.init(hardwareMap);
        telemetryX.init(telemetry);
        telemetryX.clear();

        follower = Constants.create(hardwareMap);
        Scheduler.reset();
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Override
    public void start() {
        FSM_shooter_pollen.command(FSM_Shooter_pollen.Current_State.Stop);
        FSM_shooter_nectar.command(FSM_Shooter_nectar.Current_State.Stop);
        FSM_shooter_pollen.start_teleop();
        switch (Auto_End_Pose.Start_Pose) {
            case Default:
                follower.setPose(Auto_End_Pose.Default_Start);
                check_Turret_Red = true;
                break;
            case End_Red:
                follower.setPose(Auto_End_Pose.End_Auto_Red);
                check_Turret_Red = true;
                check_shooter_pollen = true;
                check_shooter_nectar = true;
                check_turret = true;
                break;
            case End_Red_3Tips:
                follower.setPose(Auto_End_Pose.End_Auto_Red_3Tips);
                check_Turret_Red = true;
                check_shooter_pollen = true;
                check_shooter_nectar = true;
                check_turret = true;
                break;
            case End_Red_Allies:
                follower.setPose(Auto_End_Pose.End_Auto_Red_Allies);
                check_Turret_Red = true;
                check_shooter_pollen = true;
                check_shooter_nectar = true;
                check_turret = true;
                break;
            case End_Blue:
                follower.setPose(Auto_End_Pose.End_Auto_Blue);
                check_Turret_Red = false;
                check_shooter_pollen = true;
                check_shooter_nectar = true;
                check_turret = true;
                break;
            case End_Blue_3Tips:
                follower.setPose(Auto_End_Pose.End_Auto_Blue_3Tips);
                check_Turret_Red = false;
                check_shooter_pollen = true;
                check_shooter_nectar = true;
                check_turret = true;
                break;
            case End_Blue_Allies:
                follower.setPose(Auto_End_Pose.End_Auto_Blue_Allies);
                check_Turret_Red = false;
                check_shooter_pollen = true;
                check_shooter_nectar = true;
                check_turret = true;
                break;
        }
        Config_Tuning.Drive.Max_speed = 1.0;
        follower.update();
        Auto_End_Pose.Start_Pose = Auto_End_Pose.Start_pose.Default;
    }

    @Override
    public void loop() {

        // DRIVE
        if (!lock){
            double forward = -gamepad1.left_stick_y;
            double lateral = -gamepad1.left_stick_x;
            double turn = -gamepad1.right_stick_x;
            follower.manual(forward, lateral, turn);}

        if (follower.pose().y() <= -72) {// Human_red
            offset_lock_human += gamepad2.right_stick_x * 0.4;
        }else{
            offset_lock_garden += gamepad2.right_stick_x * 0.4;}

        if (Math.abs(gamepad1.left_stick_x) + Math.abs(gamepad1.left_stick_y) + Math.abs(gamepad1.right_stick_x) > 0.1){
            Is_driving = true;}
        else{ Is_driving = false;}

        if (gamepad1.triangle && check_triangle) {
            lock = true;
            check_triangle = false;
            previous_time_delay = time.milliseconds();}
        else if (!gamepad1.triangle) {check_triangle = true;}

        if (lock){
            double offset_lock;
            if (follower.pose().y() <= -72) {
                offset_lock = offset_lock_human;}
            else {
                offset_lock = offset_lock_garden;}
            Locking = hold(follower, new Pose(follower.pose().x(),follower.pose().y(),follower.pose().heading() + Math.toRadians(dis[3] - offset_lock)));
            Scheduler.schedule(Locking);
            if (Math.abs(dis[3] - offset_lock) <= 2) {
                if (check_delay_lock){
                    Delay_Macro = time.milliseconds() - previous_time_delay;
                    if (Delay_Macro >= 250){
                        check_closer_pollen = true;
                        check_delay_lock = false;}
                }
            }
        }

        if (lock && Is_driving){
            if (Locking != null){Locking.cancel();}
            Locking = null;
            lock = false;
            check_delay_lock = true;}
//        motorFL.setPower(-gamepad1.left_stick_y + gamepad1.left_stick_x + gamepad1.right_stick_x);
//        motorFR.setPower(-gamepad1.left_stick_y - gamepad1.left_stick_x - gamepad1.right_stick_x);
//        motorRL.setPower(-gamepad1.left_stick_y - gamepad1.left_stick_x + gamepad1.right_stick_x);
//        motorRR.setPower(-gamepad1.left_stick_y + gamepad1.left_stick_x - gamepad1.right_stick_x);


        // CLOSER
            // POLLEN/NECTAR
        if (gamepad1.right_trigger > 0 && check_triggerR) {
            check_closer_pollen = !check_closer_pollen;
            check_triggerR = false;
        } else if (gamepad1.right_trigger <= 0) {
            check_triggerR = true;}
        if (check_closer_pollen){
            FSM_closer_pollen.command(FSM_Closer_pollen.Current_State.Open);
            FSM_closer_nectar.command(FSM_Closer_nectar.Current_State.Open);
            FSM_intake.command(FSM_Intake.Current_State.shoot);// Intake
            RGB.setPosition(0.3);
            check_intake_shoot = true;
        }else{
            FSM_closer_pollen.command(FSM_Closer_pollen.Current_State.Close);
            FSM_closer_nectar.command(FSM_Closer_nectar.Current_State.Close);
            RGB.setPosition(0.5);
            check_intake_shoot = false;}

        // INTAKE
        // IN
        if (gamepad1.crossWasPressed() && check_cross) {
            check_intake_in = !check_intake_in;
            check_cross = false;
        } else if (!gamepad1.crossWasPressed()) {
            check_cross = true;}
        // OUT
        if (gamepad1.circleWasPressed() && check_circle) {
            check_intake_out = !check_intake_out;
            check_circle = false;
        } else if (!gamepad1.circleWasPressed()) {
            check_circle = true;}
        // BOOST
        if (gamepad2.cross){
            check_intake_boost = true;
        }else{
            check_intake_boost = false;}
        // SHOOT_CONFIG
        if (gamepad2.dpadDownWasPressed() && check_DpadDOWN){
            offset_intake -= 0.05;
            check_DpadDOWN = false;
        } else if (!gamepad2.dpadDownWasPressed()) {
            check_DpadDOWN = true;}
        if (gamepad2.dpadUpWasPressed() && check_DpadUP){
            offset_intake += 0.05;
            check_DpadUP = false;
        } else if (!gamepad2.dpadUpWasPressed()) {
            check_DpadUP = true;}
        // FUNCTION
        if (check_intake_boost){FSM_intake.command(FSM_Intake.Current_State.Boost);}
        else if (check_intake_out){FSM_intake.command(FSM_Intake.Current_State.Out);}
        else if (check_intake_shoot){FSM_intake.command(FSM_Intake.Current_State.shoot);}
        else if (check_intake_in){FSM_intake.command(FSM_Intake.Current_State.In);}
        else {FSM_intake.command(FSM_Intake.Current_State.Stop);}

        // PID_SHOOTER
        // POLLEN
        if (gamepad1.rightBumperWasPressed() && check_bumperR){
            check_shooter_pollen = !check_shooter_pollen;
            check_bumperR = false;
        } else if (!gamepad1.rightBumperWasPressed()) {
            check_bumperR = true;}
        if (gamepad2.circleWasPressed() && check_circle2){
            check_Target_Manual = !check_Target_Manual;
            check_circle2 = false;
        } else if (!gamepad2.circleWasPressed()) {
            check_circle2 = true;}
        if (check_Target_Manual && check_shooter_pollen){FSM_shooter_pollen.command(FSM_Shooter_pollen.Current_State.Manual_Target);}
        else if (check_shooter_pollen){FSM_shooter_pollen.command(FSM_Shooter_pollen.Current_State.Auto_Target);}
        else {FSM_shooter_pollen.command(FSM_Shooter_pollen.Current_State.Stop);}
        // NECTAR
        if (gamepad2.triangleWasPressed() && check_triangle2){
            check_shooter_nectar = !check_shooter_nectar;
            check_triangle2 = false;
        } else if (!gamepad2.triangleWasPressed()) {
            check_triangle2 = true;}
        if (check_shooter_nectar){
            FSM_shooter_nectar.command(FSM_Shooter_nectar.Current_State.Mid);}
        else {
            FSM_shooter_nectar.command(FSM_Shooter_nectar.Current_State.Stop);}

        // SPEED_SHOOT
        if (gamepad2.right_bumper && check_bumperR2){
            offset_speed_pollen += 5;
            check_bumperR2 = false;}
        else if(!gamepad2.right_bumper) {
            check_bumperR2 = true;}
        if (gamepad2.left_bumper&&check_bumperL2){
            Config_Tuning.FSM_Shooter.mid_nectar += 10;
            check_bumperL2 = false;}
        else if(!gamepad2.left_bumper)  {
            check_bumperL2 = true;}
        if (gamepad2.right_trigger > 0 && check_triggerR2) {
            offset_speed_pollen -= 5;
            check_triggerR2 = false;}
        else if(gamepad2.right_trigger <= 0 ) {
            check_triggerR2 = true;}
        if (gamepad2.left_trigger > 0 && check_triggerL2) {
            Config_Tuning.FSM_Shooter.mid_nectar -= 10;
            check_triggerL2 = false;}
        else if(gamepad2.left_trigger <= 0) {
            check_triggerL2 = true;}

        //Flower
        if (gamepad2.squareWasPressed() && check_square2) {
            check_square2 = false;
            check_flower = !check_flower;}
        else if (!gamepad2.squareWasPressed()) {
            check_square2 = true;}
        if (check_flower){
            flower2.setPosition(1);
        } else {
            flower2.setPosition(0.25);
        }

        // Turret // Pedro Uses

        if (gamepad1.square && check_square){
            check_turret = !check_turret;
            check_square = false;}
        else if (!gamepad1.square) {
            check_square = true;}
        if (check_turret && follower.pose().y() <=-90){// Red_Garden_Blue_Human
            FSM_turret.command(FSM_Turret.Current_State.Lock);
            dis = distance.Pythagoras(follower.pose().x(),follower.pose().y(),follower.pose().heading(), Distance.Goal.Red_Garden_Blue_Human ,check_Turret_Red,offset_garden,offset_human);}
        else if (check_turret && follower.pose().y() >= -54){ // Red_Human_Blue_Garden
            FSM_turret.command(FSM_Turret.Current_State.Lock);
            dis = distance.Pythagoras(follower.pose().x(),follower.pose().y(),follower.pose().heading(), Distance.Goal.Red_Human_Blue_Garden ,check_Turret_Red,offset_garden,offset_human);}
        else {
            FSM_turret.command(FSM_Turret.Current_State.M0);
            dis = distance.IDLE();}
        if (gamepad2.dpad_right && check_dpadR2) {
            if (follower.pose().y() <= -72)
                offset_garden += 2;
            else {offset_human += 2;}
            check_dpadR2 = false;
        } else if (!gamepad2.dpad_right) {
            check_dpadR2 = true;}
        if (gamepad2.dpad_left && check_dpadL2) {
            if (follower.pose().y() <= -72)
                offset_garden -= 2;
            else {offset_human -= 2;}
            check_dpadL2 = false;
        } else if (!gamepad2.dpad_left) {
            check_dpadL2 = true;}
        if (gamepad2.ps && check_ps2){
            check_Turret_Red = !check_Turret_Red;
            check_ps2 = false;
        } else if (!gamepad2.ps){check_ps2 = true;}

        // Reset_Pose

        if(gamepad1.left_bumper && check_bumperL) {
            if (check_Turret_Red){follower.setPose(new Pose(8,-110,0));}
            else {follower.setPose(new Pose(136,-34,180));}
            check_bumperL = false;}
        else if (!gamepad1.left_bumper){check_bumperL = true;}

        debugging();
        FSM_shooter_pollen.update_state(dis,offset_speed_pollen);
        FSM_shooter_nectar.update_state();
        FSM_intake.update_state(offset_intake);
        FSM_closer_pollen.update_state();
        FSM_closer_nectar.update_state();
        telemetryX.update();
        FSM_turret.update_state(gamepad2.left_stick_x,dis);
        follower.update();
        Scheduler.execute();
            drawing.draw(packet.fieldOverlay(),follower.pose());
            packet = new TelemetryPacket(false);
            FtcDashboard.getInstance().sendTelemetryPacket(packet);
    }
    ///////////////////////////////////////////////////////////////////////////////////////////

    public void debugging (){
        switch (debug_key){
            case 0 :
                telemetryX.addData("Velocity_pollen",FSM_shooter_pollen.get_info_shooter()[0], TelemetryX.Target.BOTH);
                telemetryX.addData("Velocity_nectar",FSM_shooter_nectar.get_info_shooter()[0], TelemetryX.Target.BOTH);
                telemetryX.addData("Target_Pollen",FSM_shooter_pollen.get_info_shooter()[1], TelemetryX.Target.BOTH);
                telemetryX.addData("Target_Nectar",FSM_shooter_nectar.get_info_shooter()[1], TelemetryX.Target.BOTH);
                telemetryX.addData("Current_State_Closer",FSM_closer_pollen.get_state(),TelemetryX.Target.BOTH);
                telemetryX.addData("theta_target",(dis[1]),TelemetryX.Target.BOTH);
                telemetryX.addData("distance_target",(dis[0]),TelemetryX.Target.BOTH);
                telemetryX.addData("X",follower.pose().x(),TelemetryX.Target.BOTH);
                telemetryX.addData("Y",follower.pose().y(),TelemetryX.Target.BOTH);
                telemetryX.addData("Heading_robot",Math.toDegrees(follower.pose().heading()),TelemetryX.Target.BOTH);
                telemetryX.addData("offset_human",offset_human,TelemetryX.Target.BOTH);
                telemetryX.addData("offset_garden",offset_garden,TelemetryX.Target.BOTH);
                telemetryX.addData("Intake_shoot",offset_intake + Config_Tuning.Intake.Intake_Shoot, TelemetryX.Target.BOTH);
                telemetryX.addData("Check-Red",check_Turret_Red, TelemetryX.Target.BOTH);
                telemetryX.addData("Target_Manual",check_Target_Manual, TelemetryX.Target.BOTH);
        }
    }
}

//                telemetryX.addData("Start_pose", Auto_End_Pose.Start_Pose, TelemetryX.Target.BOTH);
//                telemetryX.addData("offset_lock_garden",offset_lock_garden, TelemetryX.Target.BOTH);
//                telemetryX.addData("offset_lock_human",offset_lock_human, TelemetryX.Target.BOTH);

//    Follower follower;

//        follower = Constants.create(hardwareMap);
//        follower.setPose(new Pose(72,-72,0));
//        follower.update();

//        drawing.draw(packet.fieldOverlay(),follower.pose());
//        packet = new TelemetryPacket(false);
//        FtcDashboard.getInstance().sendTelemetryPacket(packet);
//        follower.update();
//        telemetryX.update();

//            if (gamepad2.dpad_left && check_dpadL2) {
//                if (state_turret_manual > 0) {
//                    state_turret_manual -= 1;
//                } else {
//                    state_turret_manual = 0;}
//                check_dpadL2 = false;
//            } else if (!gamepad2.dpad_left) {
//                check_dpadL2 = true;}
//            if (gamepad2.dpad_right && check_dpadR2) {
//                if (state_turret_manual < 4) {
//                    state_turret_manual += 1;
//                } else {
//                    state_turret_manual = 4;}
//                check_dpadR2 = false;
//            } else if (!gamepad2.dpad_right) {
//                check_dpadR2 = true;}
//            if (state_turret_manual == 0) {FSM_turret.command(FSM_Turret.Current_State.L2);}
//            if (state_turret_manual == 1) {FSM_turret.command(FSM_Turret.Current_State.L1);}
//            if (state_turret_manual == 2) {FSM_turret.command(FSM_Turret.Current_State.M0);}
//            if (state_turret_manual == 3) {FSM_turret.command(FSM_Turret.Current_State.R1);}
//            if (state_turret_manual == 4) {FSM_turret.command(FSM_Turret.Current_State.R2);}