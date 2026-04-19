package com.example.bakersspace;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.LinearLayout;

import android.widget.ImageView;


import androidx.appcompat.app.AppCompatActivity;

public class BakeMemberActivity extends AppCompatActivity {

    private EditText etName;
    private Spinner spinnerSpecialization;
    private int selectedAvatarResId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bake_member);

        etName = findViewById(R.id.etName);
        spinnerSpecialization = findViewById(R.id.spinnerSpecialization);
        Button btnCreate = findViewById(R.id.btnCreate);
        Button btnCancel = findViewById(R.id.btnCancel);

        setupAvatarPicker();

        btnCreate.setOnClickListener(v -> createMember());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void createMember() {
        String name = etName.getText().toString().trim();


        // they have to have a name
        if (name.isEmpty()) {
            Toast.makeText(this, "Don't forget to name them!", Toast.LENGTH_SHORT).show();
            return;
        }

        // get the selection they made (which specialization they picked from the array items)
        String specialization = spinnerSpecialization.getSelectedItem().toString();

        // Create the right type of crew member based on specialization

        CrewMember newMember;
        switch (specialization) {
            case "Baker":        newMember = new Baker(name); break;
            case "Chef":         newMember = new Chef(name); break;
            case "Taster":       newMember = new Taster(name); break;
            case "Waiter":       newMember = new Waiter(name); break;
            case "Confectioner": newMember = new Confectioner(name); break;
            case "Potager":      newMember = new Potager(name); break;
            default:             newMember = new Baker(name); break;
        }

        // Add them to OvenQuarters and Storage
        OvenQuarters.getInstance().bakeCrewMember(newMember);
        Storage.getInstance().bakeCrewMembers(newMember);

        Toast.makeText(this, name + " the " + specialization + " has been baked! Hehepp!-horayy! ", Toast.LENGTH_SHORT).show();
        finish(); // go back to the previous screen

        if (selectedAvatarResId != -1) {
            newMember.setAvatarResId(selectedAvatarResId);
        }
    }
    private void setupAvatarPicker() {
        int[] avatars = {
                R.drawable.avatar_1,
                R.drawable.avatar_2,
                R.drawable.avatar_3,
                R.drawable.avatar_4,
                R.drawable.avatar_5,
                R.drawable.avatar_6,
                R.drawable.avatar_7,
                R.drawable.avatar_8,
                R.drawable.avatar_9,
                R.drawable.avatar_10
        };

        LinearLayout container = findViewById(R.id.avatarContainer);

        for (int resId : avatars) {
            ImageView imageView = new ImageView(this);
            int size = 80; // dp
            int px = (int) (size * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(px, px);
            params.setMargins(8, 8, 8, 8);
            imageView.setLayoutParams(params);
            imageView.setImageResource(resId);
            imageView.setPadding(4, 4, 4, 4);

            imageView.setOnClickListener(v -> {
                for (int i = 0; i < container.getChildCount(); i++) {
                    container.getChildAt(i).setBackgroundResource(0);
                }
                // highlight selected there's a separate xml for the border
                imageView.setBackgroundResource(R.drawable.selected_border);
                selectedAvatarResId = resId;
            });

            container.addView(imageView);
        }
    }
}