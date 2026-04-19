package com.example.bakersspace;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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
    private Button launchButton, btnLog;
    private ProgressBar progressBar;
    
    private Storage storage;
    private List<CrewMember> availableMembers;
    private List<String> memberNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mission_control);

        storage = Storage.getInstance();
        initViews();
        setupSpinners();

        launchButton.setOnClickListener(v -> launchMission());
        btnLog.setOnClickListener(v -> showMissionLog());
    }

    private void initViews() {
        spinner1 = findViewById(R.id.spinner_crew1);
        spinner2 = findViewById(R.id.spinner_crew2);
        txtPreview1 = findViewById(R.id.txt_preview1);
        txtPreview2 = findViewById(R.id.txt_preview2);
        txtStatus = findViewById(R.id.txt_mission_status);
        launchButton = findViewById(R.id.btn_launch_mission);
        btnLog = findViewById(R.id.btn_mission_log);
        progressBar = findViewById(R.id.progress_mission);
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

        if (pos1 == pos2) {
            Toast.makeText(this, "Silly goose, don't duplicate people:( Choose two!", Toast.LENGTH_SHORT).show();
            return;
        }

        CrewMember cm1 = availableMembers.get(pos1);
        CrewMember cm2 = availableMembers.get(pos2);

        launchButton.setEnabled(false);
        spinner1.setEnabled(false);
        spinner2.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        txtStatus.setText("Mission in progress... Battling the sweetness!");

        new Handler().postDelayed(() -> {
            MissionControl.getInstance().launchMission(cm1, cm2);
            
            launchButton.setEnabled(true);
            spinner1.setEnabled(true);
            spinner2.setEnabled(true);
            progressBar.setVisibility(View.GONE);
            txtStatus.setText("Mission complete! Check the log for details.");

            setupSpinners();
            
            Toast.makeText(this, "Mission Finished!", Toast.LENGTH_SHORT).show();
        }, 3000);
    }

    private void showMissionLog() {
        List<String> history = MissionControl.getInstance().getMissionHistory();
        if (history.isEmpty()) {
            Toast.makeText(this, "No missions recorded yet.", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (String entry : history) {
            sb.append("• ").append(entry).append("\n\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Mission Log")
                .setMessage(sb.toString())
                .setPositiveButton("Close", null)
                .show();
    }
}
