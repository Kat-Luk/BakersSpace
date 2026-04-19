package com.example.bakersspace;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CrewMemberDetailActivity extends AppCompatActivity {

    // this is how we pass the member's ID from OvenQuarters to this screen
    public static final String EXTRA_MEMBER_ID = "member_id";

    private CrewMember member;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crew_member_detail);

        // getter: get the ID that was passed from OvenQuartersActivity
        String memberId = getIntent().getStringExtra(EXTRA_MEMBER_ID);
        member = OvenQuarters.getInstance().getCrewMember(memberId);

        if (member == null) {
            finish(); // safety check - go back if member not found
            return;
        }

        populateDetails();
        setupButtons();
    }

    private void populateDetails() {
        // show avatar
        ImageView ivAvatar = findViewById(R.id.ivAvatar);
        if (member.getAvatarResId() != -1) {
            ivAvatar.setImageResource(member.getAvatarResId());
        }

        ((TextView) findViewById(R.id.tvName)).setText(member.getName());
        ((TextView) findViewById(R.id.tvSpecialization)).setText(member.getSpecialization());
        ((TextView) findViewById(R.id.tvSkill)).setText("Skill: " + member.getSkill());
        ((TextView) findViewById(R.id.tvResilience)).setText("Resilience: " + member.getResilence());
        ((TextView) findViewById(R.id.tvEnergy)).setText("Energy: " + member.getCurrentEnergy() + "/" + member.getMaxEnergy());
        ((TextView) findViewById(R.id.tvExperience)).setText("Experience: " + member.getExperience());
    }

    private void setupButtons() {
        findViewById(R.id.btnRecharge).setOnClickListener(v -> {
            member.setCurrentEnergy(member.getMaxEnergy());
            populateDetails(); // refresh the displayed stats
            Toast.makeText(this, member.getName() + " is fully recharged!", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnSendToSim).setOnClickListener(v -> {
            if (member.getCurrentEnergy() <= 10) {
                Toast.makeText(this, "Not enough energy to train!", Toast.LENGTH_SHORT).show();
                return;
            }
            // TODO: hook into CookingSimulationActivity when ready
            Toast.makeText(this, "Sending to Cooking Simulation...", Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.btnSendToMission).setOnClickListener(v -> {
            // TODO: hook into MissionControlActivity when ready
            Toast.makeText(this, "Sending to Mission Control...", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}