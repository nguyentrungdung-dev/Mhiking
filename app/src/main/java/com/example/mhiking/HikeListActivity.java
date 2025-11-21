package com.example.mhiking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhiking.model.Hike;
import com.example.mhiking.adapter.HikeAdapter;

import java.util.ArrayList;

public class HikeListActivity extends AppCompatActivity implements HikeAdapter.OnItemClickListener {

    DatabaseHelper db;
    RecyclerView rv;
    HikeAdapter adapter;
    Button btnAdd, btnReset, btnSearch, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_list);
        db = new DatabaseHelper(this);

        rv = findViewById(R.id.rvHikes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HikeAdapter(new ArrayList<>(), this);
        rv.setAdapter(adapter);

        btnAdd = findViewById(R.id.btnAddHike);
        btnReset = findViewById(R.id.btnResetDB);
        btnSearch = findViewById(R.id.btnSearch);
        btnBack = findViewById(R.id.btnBack);

        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, HikeFormActivity.class)));
        btnSearch.setOnClickListener(v -> startActivity(new Intent(this, SearchActivity.class)));

        btnBack.setOnClickListener(v -> finish());

        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirm reset")
                    .setMessage("Are you sure you want to delete all data?")
                    .setPositiveButton("Yes", (d, w) -> {
                        db.resetDatabase();
                        loadData();
                        Toast.makeText(this, "Database reseted.", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        adapter.setItems(db.getAllHikes());
    }

    @Override
    public void onItemClick(Hike hike) {
        Intent i = new Intent(this, HikeDetailActivity.class);
        i.putExtra("hikeId", hike.getId());
        startActivity(i);
    }

    @Override
    public void onItemLongClick(Hike hike) {
        new AlertDialog.Builder(this)
                .setTitle("Delete hike")
                .setMessage("Delete: " + hike.getName() + " ?")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteHike(hike.getId());
                    loadData();
                    Toast.makeText(this, "Deleted.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
