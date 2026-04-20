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
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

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
    
    private Storage storage;
    private List<CrewMember> availableMembers;
    private List<String> memberNames;
    
    private Queue<MissionEvent> missionEvents = new LinkedList<>();
    private Handler handler = new Handler();

    private static class MissionEvent {
        String message;
        String threatName;
        int cm1Hp, cm1Max, cm2Hp, cm2Max, tHp, tMax;
        boolean isEnd = false;
        String summary;

        MissionEvent(String message, String threatName, int cm1Hp, int cm1Max, int cm2Hp, int cm2Max, int tHp, int tMax) {
            this.message = message;
            this.threatName = threatName;
            this.cm1Hp = cm1Hp; this.cm1Max = cm1Max;
            this.cm2Hp = cm2Hp; this.cm2Max = cm2Max;
            this.tHp = tHp; this.tMax = tMax;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission_control);

        storage = Storage.getInstance();
        initViews();
        setupSpinners();

        btnLaunch.setOnClickListener(v -> launchMission());
        btnLog.setOnClickListener(v -> showMissionLog());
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
        availableMembers = storage.listCrewMembers();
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
    }

    private void updatePreview(TextView tv, CrewMember cm) {
        tv.setText(String.format("Skill: %d | Resilience: %d | Energy: %d/%d", 
                cm.getSkill(), cm.getResilence(), cm.getCurrentEnergy(), cm.getMaxEnergy()));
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

        // Prep UI
        btnLaunch.setEnabled(false);
        spinner1.setEnabled(false);
        spinner2.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        layoutBattle.setVisibility(View.VISIBLE);
        
        nameCm1.setText(cm1.getName());
        nameCm2.setText(cm2.getName());
        if (cm1.getAvatarResId() != -1) imgCm1.setImageResource(cm1.getAvatarResId());
        if (cm2.getAvatarResId() != -1) imgCm2.setImageResource(cm2.getAvatarResId());
        
        missionEvents.clear();

        // Run mission and collect messages
        MissionControl.getInstance().launchMission(cm1, cm2, new MissionControl.MissionListener() {
            private int c1H, c1M, c2H, c2M, tH, tM;
            private String tName;

            @Override
            public void onActionUpdate(String message) {
                missionEvents.add(new MissionEvent(message, tName, c1H, c1M, c2H, c2M, tH, tM));
            }

            @Override
            public void onStateUpdate(String threatName, int cm1Hp, int cm1Max, int cm2Hp, int cm2Max, int threatHp, int threatMax) {
                tName = threatName;
                c1H = cm1Hp; c1M = cm1Max; c2H = cm2Hp; c2M = cm2Max; tH = threatHp; tM = threatMax;
            }

            @Override
            public void onMissionEnd(boolean success, String summary) {
                MissionEvent endEvent = new MissionEvent(summary, tName, c1H, c1M, c2H, c2M, tH, tM);
                endEvent.isEnd = true;
                endEvent.summary = summary;
                missionEvents.add(endEvent);
                displayEventsSequentially();
            }
        });
    }

    private void displayEventsSequentially() {
        if (missionEvents.isEmpty()) {
            finalizeUIAfterMission();
            return;
        }

        MissionEvent event = missionEvents.poll();
        txtStatus.setText(event.message);
        if (event.threatName != null) {
            nameThreat.setText(event.threatName);
        }
        
        // Update health bars!
        updateHpBar(hpBarCm1, hpTextCm1, event.cm1Hp, event.cm1Max);
        updateHpBar(hpBarCm2, hpTextCm2, event.cm2Hp, event.cm2Max);
        updateHpBar(hpBarThreat, hpTextThreat, event.tHp, event.tMax);

        handler.postDelayed(this::displayEventsSequentially, 1200); 
    }

    private void updateHpBar(ProgressBar bar, TextView text, int current, int max) {
        bar.setMax(max);
        bar.setProgress(current);
        text.setText("HP: " + current + "/" + max);
    }

    private void finalizeUIAfterMission() {
        btnLaunch.setEnabled(true);
        spinner1.setEnabled(true);
        spinner2.setEnabled(true);
        progressBar.setVisibility(View.GONE);
        setupSpinners();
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
}
