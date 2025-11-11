package com.example.mhiking;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mhiking.R;
import com.example.mhiking.DatabaseHelper;
import com.example.mhiking.model.Hike;

import java.util.Calendar;

// Input, Validate, Confirm
public class HikeFormActivity extends AppCompatActivity {

    EditText etName, etLocation, etLength, etDescription, etCustom1, etCustom2, etDate;
    Spinner spParking, spDifficulty;
    Button btnSave, btnCancel;
    DatabaseHelper db;
    Hike editingHike = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_form);

        db = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        etDescription = findViewById(R.id.etDescription);
        etCustom1 = findViewById(R.id.etCustom1);
        etCustom2 = findViewById(R.id.etCustom2);

        spParking = findViewById(R.id.spParking);
        spDifficulty = findViewById(R.id.spDifficulty);

        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // setup spinners
        ArrayAdapter<CharSequence> parkingAdapter = ArrayAdapter.createFromResource(this, R.array.parking_options, android.R.layout.simple_spinner_item);
        parkingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spParking.setAdapter(parkingAdapter);

        ArrayAdapter<CharSequence> diffAdapter = ArrayAdapter.createFromResource(this, R.array.difficulty_options, android.R.layout.simple_spinner_item);
        diffAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDifficulty.setAdapter(diffAdapter);

        etDate.setOnClickListener(v -> showDatePicker());

        // check if editing (intent may contain hikeId)
        long hikeId = getIntent().getLongExtra("hikeId", -1);
        if (hikeId != -1) loadHikeForEdit(hikeId);

        btnSave.setOnClickListener(v -> {
            if (validateInputs()) {
                Hike h = collectInputs();
                // show confirmation
                new AlertDialog.Builder(this)
                        .setTitle("Xác nhận chuyến đi")
                        .setMessage(buildSummary(h))
                        .setPositiveButton("Lưu", (dialog, which) -> {
                            if (editingHike == null) {
                                db.insertHike(h);
                                Toast.makeText(this, "Đã lưu.", Toast.LENGTH_SHORT).show();
                            } else {
                                h.setId(editingHike.getId());
                                db.updateHike(h);
                                Toast.makeText(this, "Đã cập nhật.", Toast.LENGTH_SHORT).show();
                            }
                            finish();
                        })
                        .setNegativeButton("Chỉnh sửa", null)
                        .show();
            }
        });

        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadHikeForEdit(long id) {
        editingHike = db.getHikeById(id);
        if (editingHike == null) return;
        etName.setText(editingHike.getName());
        etLocation.setText(editingHike.getLocation());
        etDate.setText(editingHike.getDate());
        etLength.setText(String.valueOf(editingHike.getLength()));
        etDescription.setText(editingHike.getDescription());
        etCustom1.setText(editingHike.getCustomField1());
        etCustom2.setText(editingHike.getCustomField2());

        // set spinner selections
        String park = editingHike.getParkingAvailable();
        ArrayAdapter a = (ArrayAdapter) spParking.getAdapter();
        int pos = a.getPosition(park);
        if (pos >= 0) spParking.setSelection(pos);

        ArrayAdapter b = (ArrayAdapter) spDifficulty.getAdapter();
        int pos2 = b.getPosition(editingHike.getDifficulty());
        if (pos2 >= 0) spDifficulty.setSelection(pos2);
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String s = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
            etDate.setText(s);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dp.show();
    }

    private boolean validateInputs() {
        if (TextUtils.isEmpty(etName.getText())) {
            etName.setError("Bắt buộc");
            return false;
        }
        if (TextUtils.isEmpty(etLocation.getText())) {
            etLocation.setError("Bắt buộc");
            return false;
        }
        if (TextUtils.isEmpty(etDate.getText())) {
            etDate.setError("Bắt buộc");
            return false;
        }
        if (TextUtils.isEmpty(etLength.getText())) {
            etLength.setError("Bắt buộc");
            return false;
        }
        try {
            Double.parseDouble(etLength.getText().toString());
        } catch (NumberFormatException e) {
            etLength.setError("Nhập số hợp lệ");
            return false;
        }
        return true;
    }

    private Hike collectInputs() {
        Hike h = new Hike();
        h.setName(etName.getText().toString().trim());
        h.setLocation(etLocation.getText().toString().trim());
        h.setDate(etDate.getText().toString().trim());
        h.setParkingAvailable(spParking.getSelectedItem().toString());
        h.setLength(Double.parseDouble(etLength.getText().toString()));
        h.setDifficulty(spDifficulty.getSelectedItem().toString());
        h.setDescription(etDescription.getText().toString().trim());
        h.setCustomField1(etCustom1.getText().toString().trim());
        h.setCustomField2(etCustom2.getText().toString().trim());
        return h;
    }

    private String buildSummary(Hike h) {
        return "Name: " + h.getName() + "\n"
                + "Location: " + h.getLocation() + "\n"
                + "Date: " + h.getDate() + "\n"
                + "Parking: " + h.getParkingAvailable() + "\n"
                + "Length: " + h.getLength() + "\n"
                + "Difficulty: " + h.getDifficulty() + "\n"
                + "Description: " + (h.getDescription()==null? "": h.getDescription()) + "\n"
                + "Custom1: " + (h.getCustomField1()==null? "": h.getCustomField1()) + "\n"
                + "Custom2: " + (h.getCustomField2()==null? "": h.getCustomField2());
    }
}
