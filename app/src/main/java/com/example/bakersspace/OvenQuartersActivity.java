package com.example.bakersspace;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bakersspace.adapter.CrewMemberAdapter;

import java.util.List;

public class OvenQuartersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_oven_quarters);

        recyclerView = findViewById(R.id.recyclerViewMembers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBakeNewMember).setOnClickListener(v -> {
            startActivity(new Intent(this, BakeMemberActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<CrewMember> members = OvenQuarters.getInstance().getMembers();
        recyclerView.setAdapter(new CrewMemberAdapter(members, member -> {
            Intent intent = new Intent(this, CrewMemberDetailActivity.class);
            intent.putExtra(CrewMemberDetailActivity.EXTRA_MEMBER_ID, member.getId());
            startActivity(intent);
        }));
    }
}