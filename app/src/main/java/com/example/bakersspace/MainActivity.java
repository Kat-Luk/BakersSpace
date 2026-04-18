package com.example.bakersspace;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //once other xml files are done -> uncoment
//        findViewById(R.id.btnOvenQuarters).setOnClickListener(v ->
//                startActivity(new Intent(this, activity_OvenQuarters.class)));
//
//        findViewById(R.id.btnCookingSimulation).setOnClickListener(v ->
//                startActivity(new Intent(this, activity_CookingSimulation.class)));
//
//        findViewById(R.id.btnMissionControl).setOnClickListener(v ->
//                startActivity(new Intent(this, activity_MissionControl.class)));
    }
}