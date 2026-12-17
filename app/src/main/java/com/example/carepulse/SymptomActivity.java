package com.example.carepulse;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class SymptomActivity extends AppCompatActivity {

    CheckBox fever, cough, headache, nausea, vomiting, fatigue,
            chestPain, weightLoss, dizziness, breathing,
            soreThroat, diarrhea, bodyPain, anxiety, insomnia;

    TextView result;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_symptom);

        fever = findViewById(R.id.fever);
        cough = findViewById(R.id.cough);
        headache = findViewById(R.id.headache);
        nausea = findViewById(R.id.nausea);
        vomiting = findViewById(R.id.vomiting);
        fatigue = findViewById(R.id.fatigue);
        chestPain = findViewById(R.id.chestPain);
        weightLoss = findViewById(R.id.weightLoss);
        dizziness = findViewById(R.id.dizziness);
        breathing = findViewById(R.id.breathing);
        soreThroat = findViewById(R.id.soreThroat);
        diarrhea = findViewById(R.id.diarrhea);
        bodyPain = findViewById(R.id.bodyPain);
        anxiety = findViewById(R.id.anxiety);
        insomnia = findViewById(R.id.insomnia);

        Button btnCheck = findViewById(R.id.btnCheck);
        result = findViewById(R.id.result);

        btnCheck.setOnClickListener(v -> analyzeSymptoms());
    }

    private void analyzeSymptoms() {

        if (fever.isChecked() && cough.isChecked() && soreThroat.isChecked()) {
            result.setText("🦠 Flu / Viral Infection");
        }
        else if (chestPain.isChecked() && breathing.isChecked()) {
            result.setText("⚠ Heart or Lung Problem - Consult Doctor");
        }
        else if (weightLoss.isChecked() && fatigue.isChecked()) {
            result.setText("⚠ Possible Serious Condition - Medical Checkup Needed");
        }
        else if (diarrhea.isChecked() && vomiting.isChecked()) {
            result.setText("🍽 Food Poisoning / Stomach Infection");
        }
        else if (headache.isChecked() && dizziness.isChecked()) {
            result.setText("🧠 Migraine / Stress");
        }
        else if (anxiety.isChecked() && insomnia.isChecked()) {
            result.setText("😟 Anxiety / Mental Stress");
        }
        else if (bodyPain.isChecked() && fever.isChecked()) {
            result.setText("🤒 Viral Fever / Body Infection");
        }
        else if (cough.isChecked()) {
            result.setText("🤧 Common Cold / Cough");
        }
        else {
            result.setText("✅ No major issue detected");
        }
    }
}