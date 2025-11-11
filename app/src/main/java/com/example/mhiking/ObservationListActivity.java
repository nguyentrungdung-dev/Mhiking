package com.example.mhiking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhiking.R;
import com.example.mhiking.DatabaseHelper;
import com.example.mhiking.model.Observation;
import com.example.mhiking.adapter.ObservationAdapter;

import java.util.ArrayList;

public class ObservationListActivity extends AppCompatActivity implements ObservationAdapter.OnItemClickListener {

    RecyclerView rv;
    ObservationAdapter adapter;
    DatabaseHelper db;
    long hikeId;
    Button btnAddObs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation_list);
        db = new DatabaseHelper(this);
        hikeId = getIntent().getLongExtra("hikeId", -1);

        rv = findViewById(R.id.rvObservations);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ObservationAdapter(new ArrayList<>(), this);
        rv.setAdapter(adapter);

        btnAddObs = findViewById(R.id.btnAddObservation);
        btnAddObs.setOnClickListener(v -> {
            Intent i = new Intent(this, ObservationFormActivity.class);
            i.putExtra("hikeId", hikeId);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.setItems(db.getObservationsForHike(hikeId));
    }

    @Override
    public void onItemClick(Observation o) {
        // open edit
        Intent i = new Intent(this, ObservationFormActivity.class);
        i.putExtra("observationId", o.getId());
        i.putExtra("hikeId", hikeId);
        startActivity(i);
    }

    @Override
    public void onItemLongClick(Observation o) {
        db.deleteObservation(o.getId());
        adapter.setItems(db.getObservationsForHike(hikeId));
    }
}
