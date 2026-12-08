package com.example.olitrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TripActivity extends AppCompatActivity {
    public static final String EXTRA_TOTAL_KM = "com.example.olitrack.extra.TOTAL_KM";
    public static final String EXTRA_ADDED_KM = "com.example.olitrack.extra.ADDED_KM";

    private final OilCalculator oilCalculator = new OilCalculator();

    private EditText editTripKm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip);

        int totalKm = getIntent().getIntExtra(EXTRA_TOTAL_KM, 0);
        TextView textCurrentTotal = findViewById(R.id.text_current_total);
        textCurrentTotal.setText(getString(R.string.current_total, OilCalculator.formatKm(totalKm)));

        editTripKm = findViewById(R.id.edit_trip_km);

        Button buttonSave = findViewById(R.id.button_save_trip);
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTrip();
            }
        });
    }

    private void saveTrip() {
        String tripText = editTripKm.getText().toString();

        int check = oilCalculator.validateKmInput(tripText);
        if (check == OilCalculator.INPUT_EMPTY) {
            editTripKm.setError(getString(R.string.error_empty));
            return;
        } else if (check == OilCalculator.INPUT_NOT_NUMBER) {
            editTripKm.setError(getString(R.string.error_not_number));
            return;
        } else if (check == OilCalculator.INPUT_NOT_POSITIVE) {
            editTripKm.setError(getString(R.string.error_not_positive));
            return;
        }

        Intent replyIntent = new Intent();
        replyIntent.putExtra(EXTRA_ADDED_KM, Integer.parseInt(tripText.trim()));
        setResult(RESULT_OK, replyIntent);
        finish();
    }
}
