package com.example.mhiking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mhiking.R;
import com.example.mhiking.DatabaseHelper;
import com.example.mhiking.model.Hike;

public class HikeDetailActivity extends AppCompatActivity {

    TextView tvName, tvLocation, tvDate, tvParking, tvLength, tvDifficulty, tvDescription, tvCustom1, tvCustom2;
    Button btnEdit, btnDelete, btnObservations;
    DatabaseHelper db;
    long hikeId;
    Hike hike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        db = new DatabaseHelper(this);

        tvName = findViewById(R.id.tvName);
        tvLocation = findViewById(R.id.tvLocation);
        tvDate = findViewById(R.id.tvDate);
        tvParking = findViewById(R.id.tvParking);
        tvLength = findViewById(R.id.tvLength);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvDescription = findViewById(R.id.tvDescription);
        tvCustom1 = findViewById(R.id.tvCustom1);
        tvCustom2 = findViewById(R.id.tvCustom2);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnObservations = findViewById(R.id.btnObservations);

        hikeId = getIntent().getLongExtra("hikeId", -1);

        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, HikeFormActivity.class);
            i.putExtra("hikeId", hikeId);
            startActivity(i);
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete")
                    .setMessage("Delete hike?")
                    .setPositiveButton("Delete", (d,w)-> {
                        db.deleteHike(hikeId);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnObservations.setOnClickListener(v -> {
            Intent i = new Intent(this, ObservationListActivity.class);
            i.putExtra("hikeId", hikeId);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        hike = db.getHikeById(hikeId);
        if (hike == null) {
            finish();
            return;
        }
        tvName.setText(hike.getName());
        tvLocation.setText(hike.getLocation());
        tvDate.setText(hike.getDate());
        tvParking.setText(hike.getParkingAvailable());
        tvLength.setText(String.valueOf(hike.getLength()));
        tvDifficulty.setText(hike.getDifficulty());
        tvDescription.setText(hike.getDescription()==null? "": hike.getDescription());
        tvCustom1.setText(hike.getCustomField1()==null? "": hike.getCustomField1());
        tvCustom2.setText(hike.getCustomField2()==null? "": hike.getCustomField2());
    }
}
