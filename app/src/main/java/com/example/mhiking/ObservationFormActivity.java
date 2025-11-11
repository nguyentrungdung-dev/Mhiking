package com.example.mhiking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mhiking.R;
import com.example.mhiking.DatabaseHelper;
import com.example.mhiking.model.Observation;

import java.util.Calendar;
import java.util.Locale;

public class ObservationFormActivity extends AppCompatActivity {

    EditText etObservation, etTime, etComments;
    Button btnSave;
    DatabaseHelper db;
    long hikeId;
    Observation editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation_form);

        db = new DatabaseHelper(this);
        etObservation = findViewById(R.id.etObservation);
        etTime = findViewById(R.id.etTime);
        etComments = findViewById(R.id.etComments);
        btnSave = findViewById(R.id.btnSaveObs);

        hikeId = getIntent().getLongExtra("hikeId", -1);
        long obsId = getIntent().getLongExtra("observationId", -1);
        if (obsId != -1) {
            editing = db.getObservationById(obsId);
            if (editing != null) {
                etObservation.setText(editing.getObservation());
                etTime.setText(editing.getTimeOfObservation());
                etComments.setText(editing.getAdditionalComments());
            }
        } else {
            // default time = now
            etTime.setText(getNowString());
        }

        etTime.setOnClickListener(v -> showDateTimePicker());

        btnSave.setOnClickListener(v -> {
            if (TextUtils.isEmpty(etObservation.getText())) {
                etObservation.setError("Bắt buộc");
                return;
            }
            Observation o = new Observation();
            o.setHikeId(hikeId);
            o.setObservation(etObservation.getText().toString().trim());
            o.setTimeOfObservation(etTime.getText().toString().trim());
            o.setAdditionalComments(etComments.getText().toString().trim());
            if (editing == null) {
                db.insertObservation(o);
                Toast.makeText(this, "Đã thêm quan sát", Toast.LENGTH_SHORT).show();
            } else {
                o.setId(editing.getId());
                db.updateObservation(o);
                Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
            }
            finish();
        });
    }

    private void showDateTimePicker() {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            final int y = year, m = month, d = dayOfMonth;
            TimePickerDialog tp = new TimePickerDialog(this, (view1, hourOfDay, minute) -> {
                String s = String.format(Locale.getDefault(), "%04d-%02d-%02d %02d:%02d:00", y, m + 1, d, hourOfDay, minute);
                etTime.setText(s);
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
            tp.show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }

    private String getNowString() {
        java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return fmt.format(new java.util.Date());
    }
}
