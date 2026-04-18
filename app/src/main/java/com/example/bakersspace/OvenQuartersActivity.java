package com.example.bakersspace;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bakersspace.adapter.CrewMemberAdapter;

import java.util.List;

public class OvenQuartersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_oven_quarters);

        List<CrewMember> members = OvenQuarters.getInstance().getMembers();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewMembers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new CrewMemberAdapter(members, member -> {
            // TODO: uncomment once CrewMemberDetailsActivity exists
            // Intent intent = new Intent(this, CrewMemberDetailsActivity.class);
            // intent.putExtra("CREW_MEMBER_ID", member.getId());
            // startActivity(intent);
        }));

        findViewById(R.id.btnBakeNewMember).setOnClickListener(v -> {
            // TODO: uncomment once BakeMemberActivity exists
            // startActivity(new Intent(this, BakeMemberActivity.class));
        });
    }
}