package com.example.bakersspace;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BakeMemberActivity extends AppCompatActivity {

    private EditText etName;
    private Spinner spinnerSpecialization;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bake_member);

        etName = findViewById(R.id.etName);
        spinnerSpecialization = findViewById(R.id.spinnerSpecialization);
        Button btnCreate = findViewById(R.id.btnCreate);
        Button btnCancel = findViewById(R.id.btnCancel);

        btnCreate.setOnClickListener(v -> createMember());
        btnCancel.setOnClickListener(v -> finish()); // finish() just closes this screen
    }

    private void createMember() {
        String name = etName.getText().toString().trim();

        // Make sure they actually typed a name
        if (name.isEmpty()) {
            Toast.makeText(this, "Don't forget to name them!", Toast.LENGTH_SHORT).show();
            return;
        }

        // get the selection they made (which specialization they picked)
        String specialization = spinnerSpecialization.getSelectedItem().toString();

        // Create the right type of crew member based on specialization
        //idk yet how to make them have pictures or icons next to the professions lol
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
    }
}