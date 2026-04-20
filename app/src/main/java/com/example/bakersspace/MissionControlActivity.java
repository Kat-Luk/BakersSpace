package com.example.bakersspace;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MissionControlActivity extends AppCompatActivity {

    private Spinner spinner1, spinner2;
    private TextView txtPreview1, txtPreview2, txtStatus;
    private Button btnLaunch, btnLog;
    private ProgressBar progressBar;
    
    // Battle time!
    private LinearLayout layoutBattle;
    private ImageView imgCm1, imgCm2;
    private TextView nameCm1, nameCm2, nameThreat;
    private ProgressBar hpBarCm1, hpBarCm2, hpBarThreat;
    private TextView hpTextCm1, hpTextCm2, hpTextThreat;
    
    private List<CrewMember> availableMembers;
    private List<String> memberNames;
    
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission_control);

        initViews();
        setupSpinners();

        btnLaunch.setOnClickListener(v -> launchMission());
        btnLog.setOnClickListener(v -> showMissionLog());

        resumeActiveMission();
    }

    private void initViews() {
        spinner1 = findViewById(R.id.spinner_crew1);
        spinner2 = findViewById(R.id.spinner_crew2);
        txtPreview1 = findViewById(R.id.txt_preview1);
        txtPreview2 = findViewById(R.id.txt_preview2);
        txtStatus = findViewById(R.id.txt_mission_status);
        btnLaunch = findViewById(R.id.btn_launch_mission);
        btnLog = findViewById(R.id.btn_mission_log);
        progressBar = findViewById(R.id.progress_mission);
        
        layoutBattle = findViewById(R.id.layout_battle_display);
        imgCm1 = findViewById(R.id.img_cm1);
        imgCm2 = findViewById(R.id.img_cm2);
        nameCm1 = findViewById(R.id.name_cm1);
        nameCm2 = findViewById(R.id.name_cm2);
        nameThreat = findViewById(R.id.name_threat);
        hpBarCm1 = findViewById(R.id.hp_bar_cm1);
        hpBarCm2 = findViewById(R.id.hp_bar_cm2);
        hpBarThreat = findViewById(R.id.hp_bar_threat);
        hpTextCm1 = findViewById(R.id.hp_text_cm1);
        hpTextCm2 = findViewById(R.id.hp_text_cm2);
        hpTextThreat = findViewById(R.id.hp_text_threat);
    }

    private void setupSpinners() {
        // Only show members currently in Oven Quarters (who aren't already busy)
        availableMembers = OvenQuarters.getInstance().getMembers();
        memberNames = new ArrayList<>();
        for (CrewMember cm : availableMembers) {
            memberNames.add(cm.getName() + " (" + cm.getSpecialization() + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, memberNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinner1.setAdapter(adapter);
        spinner2.setAdapter(adapter);

        spinner1.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePreview(txtPreview1, availableMembers.get(position));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinner2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePreview(txtPreview2, availableMembers.get(position));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        if (availableMembers.size() < 2 && !SimulationManager.getInstance().isMissionActive()) {
            txtStatus.setText("Not enough crew members in Oven Quarters!");
            btnLaunch.setEnabled(false);
        } else {
            btnLaunch.setEnabled(true);
        }
    }

    private void updatePreview(TextView tv, CrewMember cm) {
        tv.setText(String.format("Skill: %d | Resilience: %d | Energy: %d/%d", 
                cm.getSkill(), cm.getResilence(), cm.getCurrentEnergy(), cm.getMaxEnergy()));
    }

    private void resumeActiveMission() {
        if (SimulationManager.getInstance().isMissionActive()) {
            attachToMission();
        }
    }

    private void launchMission() {
        int pos1 = spinner1.getSelectedItemPosition();
        int pos2 = spinner2.getSelectedItemPosition();

        if (pos1 == -1 || pos2 == -1) {
            Toast.makeText(this, "Select two members!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pos1 == pos2) {
            Toast.makeText(this, "Silly, choose two different people:)!", Toast.LENGTH_SHORT).show();
            return;
        }

        CrewMember cm1 = availableMembers.get(pos1);
        CrewMember cm2 = availableMembers.get(pos2);

        SimulationManager.getInstance().startMission(cm1, cm2);
        attachToMission();
    }

    private void attachToMission() {
        btnLaunch.setEnabled(false);
        spinner1.setEnabled(false);
        spinner2.setEnabled(false);
        
        boolean isComplete = SimulationManager.getInstance().isMissionComplete();
        progressBar.setVisibility(isComplete ? View.GONE : View.VISIBLE);
        layoutBattle.setVisibility(View.VISIBLE);
        
        CrewMember cm1 = SimulationManager.getInstance().getMissionCm1();
        CrewMember cm2 = SimulationManager.getInstance().getMissionCm2();
        
        if (cm1 == null || cm2 == null) return;
        
        nameCm1.setText(cm1.getName());
        nameCm2.setText(cm2.getName());
        if (cm1.getAvatarResId() != -1) imgCm1.setImageResource(cm1.getAvatarResId());
        if (cm2.getAvatarResId() != -1) imgCm2.setImageResource(cm2.getAvatarResId());

        SimulationManager.getInstance().setMissionListener(new MissionControl.MissionListener() {
            @Override
            public void onActionUpdate(String message) {
                runOnUiThread(() -> txtStatus.setText(message));
            }

            @Override
            public void onStateUpdate(String threatName, int cm1Hp, int cm1Max, int cm2Hp, int cm2Max, int threatHp, int threatMax) {
                runOnUiThread(() -> {
                    nameThreat.setText(threatName);
                    updateHpBar(hpBarCm1, hpTextCm1, cm1Hp, cm1Max);
                    updateHpBar(hpBarCm2, hpTextCm2, cm2Hp, cm2Max);
                    updateHpBar(hpBarThreat, hpTextThreat, threatHp, threatMax);
                });
            }

            @Override
            public void onMissionEnd(boolean success, String summary) {
                runOnUiThread(() -> {
                    txtStatus.setText(summary);
                    progressBar.setVisibility(View.GONE);
                    btnLaunch.setEnabled(true);
                    btnLaunch.setText("Return to Quarters");
                    btnLaunch.setOnClickListener(v -> {
                        SimulationManager.getInstance().clearMission();
                        setupSpinners();
                        recreate();
                    });
                });
            }
        });
    }

    private void updateHpBar(ProgressBar bar, TextView text, int current, int max) {
        bar.setMax(max);
        bar.setProgress(current);
        text.setText("HP: " + current + "/" + max);
    }

    private void showMissionLog() {
        List<String> history = MissionControl.getInstance().getMissionHistory();
        if (history.isEmpty()) {
            Toast.makeText(this, "No missions yet:(.", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (String entry : history) sb.append("• ").append(entry).append("\n\n");

        new AlertDialog.Builder(this)
                .setTitle("Mission Log")
                .setMessage(sb.toString())
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SimulationManager.getInstance().setMissionListener(null);
    }
}
