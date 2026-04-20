package com.example.bakersspace;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class CookingSimulationActivity extends AppCompatActivity {

    private Spinner spinnerTrainee;
    private TextView txtPreview, txtStatus, txtDisplayName, txtStats;
    private Button btnStart, btnFinish;
    private ProgressBar progressSimRunning, progressEnergyBar;
    private LinearLayout layoutProgress;

    private List<CrewMember> availableMembers;
    private List<String> memberNames;
    private CrewMember selectedMember;
    
    private Handler handler = new Handler();
    private CookingSimulation currentSim;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cooking_simulation);

        initViews();
        setupSpinner();

        btnStart.setOnClickListener(v -> startTraining());
        btnFinish.setOnClickListener(v -> finishTraining());
        
        resumeActiveSimulation();
    }

    private void initViews() {
        spinnerTrainee = findViewById(R.id.spinner_trainee);
        txtPreview = findViewById(R.id.txt_trainee_preview);
        txtStatus = findViewById(R.id.txt_sim_status);
        txtDisplayName = findViewById(R.id.txt_display_name);
        txtStats = findViewById(R.id.txt_training_stats);
        btnStart = findViewById(R.id.btn_start_training);
        btnFinish = findViewById(R.id.btn_finish_and_return);
        progressSimRunning = findViewById(R.id.progress_sim_running);
        progressEnergyBar = findViewById(R.id.progress_training_bar);
        layoutProgress = findViewById(R.id.layout_training_progress);
    }

    private void setupSpinner() {
        // Only show members currently in Oven Quarters (who aren't already training or on a mission)
        availableMembers = OvenQuarters.getInstance().getMembers();
        memberNames = new ArrayList<>();
        for (CrewMember cm : availableMembers) {
            memberNames.add(cm.getName() + " (" + cm.getSpecialization() + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, memberNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTrainee.setAdapter(adapter);

        spinnerTrainee.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedMember = availableMembers.get(position);
                txtPreview.setText("Skill: " + selectedMember.getSkill() + " | Energy: " + selectedMember.getCurrentEnergy() + "/" + selectedMember.getMaxEnergy());
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        if (availableMembers.isEmpty()) {
            txtPreview.setText("No crew members available in Oven Quarters.");
            btnStart.setEnabled(false);
        } else {
            btnStart.setEnabled(true);
        }
    }

    private void resumeActiveSimulation() {
        if (!SimulationManager.getInstance().getActiveSimulations().isEmpty()) {
            String firstId = SimulationManager.getInstance().getActiveSimulations().keySet().iterator().next();
            attachToSimulation(SimulationManager.getInstance().getSimulation(firstId));
        }
    }

    private void startTraining() {
        if (selectedMember == null) return;
        if (selectedMember.getCurrentEnergy() <= 10) {
            Toast.makeText(this, "Too tired to train!", Toast.LENGTH_SHORT).show();
            return;
        }

        // The simulation manager handles removing them from Oven Quarters
        SimulationManager.getInstance().startSimulation(selectedMember);
        OvenQuarters.getInstance().removeCrewMember(selectedMember.getId());
        attachToSimulation(SimulationManager.getInstance().getSimulation(selectedMember.getId()));
    }

    private void attachToSimulation(CookingSimulation sim) {
        currentSim = sim;
        
        btnStart.setEnabled(false);
        spinnerTrainee.setEnabled(false);
        layoutProgress.setVisibility(View.VISIBLE);
        progressSimRunning.setVisibility(sim.isComplete() ? View.GONE : View.VISIBLE);
        txtDisplayName.setText(sim.getTrainee().getName());
        btnFinish.setVisibility(sim.isComplete() ? View.VISIBLE : View.GONE);

        sim.setListener(new CookingSimulation.SimulationListener() {
            @Override
            public void onActionUpdate(String message) {
                runOnUiThread(() -> txtStatus.setText(message));
            }

            @Override
            public void onProgressUpdate(int round, int totalRounds, int currentEnergy, int maxEnergy, int xp) {
                runOnUiThread(() -> {
                    progressEnergyBar.setMax(maxEnergy);
                    progressEnergyBar.setProgress(currentEnergy);
                    txtStats.setText("Round: " + round + "/" + totalRounds + " | Energy: " + currentEnergy + "/" + maxEnergy + " | XP: " + xp);
                });
            }

            @Override
            public void onSimulationEnd(String summary) {
                runOnUiThread(() -> {
                    txtStatus.setText(summary);
                    progressSimRunning.setVisibility(View.GONE);
                    btnFinish.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private void hideSimulationUI() {
        btnStart.setEnabled(true);
        spinnerTrainee.setEnabled(true);
        layoutProgress.setVisibility(View.GONE);
        progressSimRunning.setVisibility(View.GONE);
        btnFinish.setVisibility(View.GONE);
        txtStatus.setText("Ready to train...");
    }

    private void finishTraining() {
        if (currentSim != null) {
            currentSim.finishAndReturn(OvenQuarters.getInstance());
            SimulationManager.getInstance().removeSimulation(currentSim.getTrainee().getId());
        }
        
        currentSim = null;
        hideSimulationUI();
        setupSpinner();
        Toast.makeText(this, "Member returned to Oven Quarters!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (currentSim != null) currentSim.setListener(null);
    }
}
