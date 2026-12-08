package com.example.olitrack;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = MainActivity.class.getSimpleName();

    private static final int REQUEST_MOTOR = 1;
    private static final int REQUEST_TRIP = 2;

    private static final String PREFS_NAME = "olitrack_data";
    private static final String KEY_OWNER = "owner_name";
    private static final String KEY_BRAND = "motor_brand";
    private static final String KEY_TYPE = "motor_type";
    private static final String KEY_INTERVAL = "oil_interval_km";
    private static final String KEY_TOTAL = "total_km";
    private static final String KEY_LAST_OIL = "last_oil_change_km";

    private static final int DEFAULT_INTERVAL_KM = 0;

    private String ownerName;
    private String motorBrand;
    private String motorType;
    private int oilIntervalKm;
    private int totalKm;
    private int lastOilChangeKm;

    private final OilCalculator oilCalculator = new OilCalculator();

    private TextView textOwner;
    private TextView textMotor;
    private TextView textTotalKm;
    private TextView textInterval;
    private TextView textLastOil;
    private TextView textNextOil;
    private TextView textRemaining;
    private TextView textStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate dipanggil");

        textOwner = findViewById(R.id.text_owner);
        textMotor = findViewById(R.id.text_motor);
        textTotalKm = findViewById(R.id.text_total_km);
        textInterval = findViewById(R.id.text_interval);
        textLastOil = findViewById(R.id.text_last_oil);
        textNextOil = findViewById(R.id.text_next_oil);
        textRemaining = findViewById(R.id.text_remaining);
        textStatus = findViewById(R.id.text_status);

        Button buttonAddTrip = findViewById(R.id.button_add_trip);
        buttonAddTrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTripForm();
            }
        });

        Button buttonOilChange = findViewById(R.id.button_oil_change);
        buttonOilChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showOilChangeDialog();
            }
        });

        Button buttonMotorSettings = findViewById(R.id.button_motor_settings);
        buttonMotorSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openMotorSettings();
            }
        });

        loadData();
        showDashboard();
    }

    private void showDashboard() {
        String motorName = (motorBrand + " " + motorType).trim();
        if (motorName.isEmpty()) {
            textMotor.setText(R.string.motor_empty);
            textOwner.setText(R.string.owner_empty);
        } else {
            textMotor.setText(motorName);
            textOwner.setText(getString(R.string.owner_format, ownerName));
        }

        textTotalKm.setText(OilCalculator.formatKm(totalKm));
        textLastOil.setText(OilCalculator.formatKm(lastOilChangeKm));

        if (oilIntervalKm == 0) {
            textInterval.setText(R.string.not_set);
            textNextOil.setText(R.string.empty_value);
            textRemaining.setText(R.string.empty_value);
            textStatus.setText(R.string.status_not_set);
            textStatus.setTextColor(getColor(R.color.text_secondary));
            Log.d(TAG, "Dashboard: data motor belum diatur");
            return;
        }

        textInterval.setText(OilCalculator.formatKm(oilIntervalKm));
        int nextOilChangeKm = oilCalculator.calculateNextOilChangeKm(oilIntervalKm, lastOilChangeKm);
        textNextOil.setText(OilCalculator.formatKm(nextOilChangeKm));

        int remainingKm = oilCalculator.calculateRemainingKm(oilIntervalKm, totalKm, lastOilChangeKm);
        if (remainingKm < 0) {
            textRemaining.setText(getString(R.string.overdue_km, OilCalculator.formatKm(-remainingKm)));
        } else {
            textRemaining.setText(OilCalculator.formatKm(remainingKm));
        }

        String status = oilCalculator.getOilStatus(remainingKm);
        textStatus.setText(status);
        if (status.equals(OilCalculator.STATUS_SAFE)) {
            textStatus.setTextColor(getColor(R.color.status_safe));
        } else if (status.equals(OilCalculator.STATUS_SOON)) {
            textStatus.setTextColor(getColor(R.color.status_warning));
        } else {
            textStatus.setTextColor(getColor(R.color.status_danger));
        }
        Log.d(TAG, "Dashboard: total=" + totalKm + ", sisa=" + remainingKm + ", status=" + status);
    }

    private void openMotorSettings() {
        Intent intent = new Intent(this, MotorActivity.class);
        intent.putExtra(MotorActivity.EXTRA_OWNER_NAME, ownerName);
        intent.putExtra(MotorActivity.EXTRA_MOTOR_BRAND, motorBrand);
        intent.putExtra(MotorActivity.EXTRA_MOTOR_TYPE, motorType);
        intent.putExtra(MotorActivity.EXTRA_OIL_INTERVAL, oilIntervalKm);
        startActivityForResult(intent, REQUEST_MOTOR);
    }

    private void openTripForm() {
        Intent intent = new Intent(this, TripActivity.class);
        intent.putExtra(TripActivity.EXTRA_TOTAL_KM, totalKm);
        startActivityForResult(intent, REQUEST_TRIP);
    }

    private void showOilChangeDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(MainActivity.this);
        alertDialog.setTitle(R.string.dialog_oil_title);
        alertDialog.setMessage(getString(R.string.dialog_oil_message, OilCalculator.formatKm(totalKm)));

        alertDialog.setPositiveButton(R.string.dialog_yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                lastOilChangeKm = totalKm;
                saveData();
                showDashboard();
                Toast.makeText(MainActivity.this,
                        getString(R.string.toast_oil_saved, OilCalculator.formatKm(totalKm)),
                        Toast.LENGTH_SHORT).show();
            }
        });

        alertDialog.setNegativeButton(R.string.dialog_cancel, null);
        alertDialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) {
            return;
        }

        if (requestCode == REQUEST_MOTOR) {
            ownerName = data.getStringExtra(MotorActivity.EXTRA_OWNER_NAME);
            motorBrand = data.getStringExtra(MotorActivity.EXTRA_MOTOR_BRAND);
            motorType = data.getStringExtra(MotorActivity.EXTRA_MOTOR_TYPE);
            oilIntervalKm = data.getIntExtra(MotorActivity.EXTRA_OIL_INTERVAL, DEFAULT_INTERVAL_KM);
            saveData();
            showDashboard();
            Toast.makeText(this, R.string.toast_motor_saved, Toast.LENGTH_SHORT).show();
        } else if (requestCode == REQUEST_TRIP) {
            int addedKm = data.getIntExtra(TripActivity.EXTRA_ADDED_KM, 0);
            totalKm = totalKm + addedKm;
            saveData();
            showDashboard();
            Toast.makeText(this,
                    getString(R.string.toast_trip_saved, OilCalculator.formatKm(totalKm)),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_motor_settings) {
            openMotorSettings();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void saveData() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_OWNER, ownerName);
        editor.putString(KEY_BRAND, motorBrand);
        editor.putString(KEY_TYPE, motorType);
        editor.putInt(KEY_INTERVAL, oilIntervalKm);
        editor.putInt(KEY_TOTAL, totalKm);
        editor.putInt(KEY_LAST_OIL, lastOilChangeKm);
        editor.apply();
        Log.d(TAG, "Data disimpan ke SharedPreferences");
    }

    private void loadData() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        ownerName = preferences.getString(KEY_OWNER, "");
        motorBrand = preferences.getString(KEY_BRAND, "");
        motorType = preferences.getString(KEY_TYPE, "");
        oilIntervalKm = preferences.getInt(KEY_INTERVAL, DEFAULT_INTERVAL_KM);
        totalKm = preferences.getInt(KEY_TOTAL, 0);
        lastOilChangeKm = preferences.getInt(KEY_LAST_OIL, 0);
    }
}
