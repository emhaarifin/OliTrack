package com.example.olitrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class MotorActivity extends AppCompatActivity {
    public static final String EXTRA_OWNER_NAME = "com.example.olitrack.extra.OWNER_NAME";
    public static final String EXTRA_MOTOR_BRAND = "com.example.olitrack.extra.MOTOR_BRAND";
    public static final String EXTRA_MOTOR_TYPE = "com.example.olitrack.extra.MOTOR_TYPE";
    public static final String EXTRA_OIL_INTERVAL = "com.example.olitrack.extra.OIL_INTERVAL";

    private final OilCalculator oilCalculator = new OilCalculator();

    private EditText editOwner;
    private EditText editBrand;
    private EditText editType;
    private EditText editInterval;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_motor);

        editOwner = findViewById(R.id.edit_owner);
        editBrand = findViewById(R.id.edit_brand);
        editType = findViewById(R.id.edit_type);
        editInterval = findViewById(R.id.edit_interval);

        if (savedInstanceState == null) {
            Intent intent = getIntent();
            editOwner.setText(intent.getStringExtra(EXTRA_OWNER_NAME));
            editBrand.setText(intent.getStringExtra(EXTRA_MOTOR_BRAND));
            editType.setText(intent.getStringExtra(EXTRA_MOTOR_TYPE));
            int interval = intent.getIntExtra(EXTRA_OIL_INTERVAL, 0);
            if (interval > 0) {
                editInterval.setText(String.valueOf(interval));
            }
        }

        Button buttonSave = findViewById(R.id.button_save_motor);
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveMotor();
            }
        });
    }

    private void saveMotor() {
        String owner = editOwner.getText().toString().trim();
        String brand = editBrand.getText().toString().trim();
        String type = editType.getText().toString().trim();
        String intervalText = editInterval.getText().toString();

        boolean valid = true;
        if (owner.isEmpty()) {
            editOwner.setError(getString(R.string.error_empty));
            valid = false;
        }
        if (brand.isEmpty()) {
            editBrand.setError(getString(R.string.error_empty));
            valid = false;
        }
        if (type.isEmpty()) {
            editType.setError(getString(R.string.error_empty));
            valid = false;
        }

        int intervalCheck = oilCalculator.validateKmInput(intervalText);
        if (intervalCheck == OilCalculator.INPUT_EMPTY) {
            editInterval.setError(getString(R.string.error_empty));
            valid = false;
        } else if (intervalCheck == OilCalculator.INPUT_NOT_NUMBER) {
            editInterval.setError(getString(R.string.error_not_number));
            valid = false;
        } else if (intervalCheck == OilCalculator.INPUT_NOT_POSITIVE) {
            editInterval.setError(getString(R.string.error_not_positive));
            valid = false;
        }

        if (!valid) {
            return;
        }

        Intent replyIntent = new Intent();
        replyIntent.putExtra(EXTRA_OWNER_NAME, owner);
        replyIntent.putExtra(EXTRA_MOTOR_BRAND, brand);
        replyIntent.putExtra(EXTRA_MOTOR_TYPE, type);
        replyIntent.putExtra(EXTRA_OIL_INTERVAL, Integer.parseInt(intervalText.trim()));
        setResult(RESULT_OK, replyIntent);
        finish();
    }
}
