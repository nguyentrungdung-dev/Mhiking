package com.example.mhiking;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhiking.adapter.HikeAdapter;
import com.example.mhiking.model.Hike;

import java.util.ArrayList;
import java.util.Calendar;

public class SearchActivity extends AppCompatActivity implements HikeAdapter.OnItemClickListener {

    Spinner spFilterType;
    EditText etSearchValue, etMinLength, etMaxLength;
    Button btnApply, btnBack;
    TextView tvDateSelected, tvDistanceRange;
    SeekBar seekDistance;
    RecyclerView rvResults;
    DatabaseHelper db;
    HikeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        db = new DatabaseHelper(this);

        spFilterType = findViewById(R.id.spFilterType);
        etSearchValue = findViewById(R.id.etSearchValue);
        etMinLength = findViewById(R.id.etMinLength);
        etMaxLength = findViewById(R.id.etMaxLength);
        tvDateSelected = findViewById(R.id.tvDateSelected);
        seekDistance = findViewById(R.id.seekDistance);
        tvDistanceRange = findViewById(R.id.tvDistanceRange);
        btnApply = findViewById(R.id.btnApplyFilter);
        btnBack = findViewById(R.id.btnBackMain);
        rvResults = findViewById(R.id.rvSearchResults);

        rvResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HikeAdapter(new ArrayList<>(), this);
        rvResults.setAdapter(adapter);

        // Spinner setup
        spFilterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String selected = parent.getItemAtPosition(pos).toString();
                etSearchValue.setVisibility(View.GONE);
                etMinLength.setVisibility(View.GONE);
                etMaxLength.setVisibility(View.GONE);
                tvDateSelected.setVisibility(View.GONE);
                seekDistance.setVisibility(View.GONE);
                tvDistanceRange.setVisibility(View.GONE);

                switch (selected) {
                    case "Tên":
                    case "Địa điểm":
                        etSearchValue.setHint("Nhập " + selected.toLowerCase());
                        etSearchValue.setVisibility(View.VISIBLE);
                        break;
                    case "Ngày":
                        tvDateSelected.setVisibility(View.VISIBLE);
                        break;
                    case "Khoảng cách":
                        etMinLength.setVisibility(View.VISIBLE);
                        etMaxLength.setVisibility(View.VISIBLE);
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Date picker
        tvDateSelected.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, dayOfMonth) ->
                    tvDateSelected.setText(String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        // SeekBar for distance
        seekDistance.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvDistanceRange.setText("Khoảng cách: " + progress + " km");
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Search logic
        btnApply.setOnClickListener(v -> {
            String type = spFilterType.getSelectedItem().toString();
            ArrayList<Hike> results = new ArrayList<>();

            switch (type) {
                case "Tên":
                    results = db.searchHikes(etSearchValue.getText().toString(), null, null, null, null);
                    break;
                case "Địa điểm":
                    results = db.searchHikes(null, etSearchValue.getText().toString(), null, null, null);
                    break;
                case "Ngày":
                    results = db.searchHikes(null, null, null, null, tvDateSelected.getText().toString());
                    break;
                case "Khoảng cách":
                    Double min = etMinLength.getText().toString().isEmpty() ? null : Double.parseDouble(etMinLength.getText().toString());
                    Double max = etMaxLength.getText().toString().isEmpty() ? null : Double.parseDouble(etMaxLength.getText().toString());
                    results = db.searchHikes(null, null, min, max, null);
                    break;
            }

            adapter.setItems(results);
            Toast.makeText(this, "Tìm thấy " + results.size() + " kết quả", Toast.LENGTH_SHORT).show();
        });

        // Back to main
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onItemClick(Hike hike) {
        Intent i = new Intent(this, HikeDetailActivity.class);
        i.putExtra("hikeId", hike.getId());
        startActivity(i);
    }

    @Override
    public void onItemLongClick(Hike hike) {
        // Không dùng
    }
}
