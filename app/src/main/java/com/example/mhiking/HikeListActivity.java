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

        btnBack.setOnClickListener(v -> finish()); // Quay lại MainActivity

        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Xác nhận đặt lại")
                    .setMessage("Bạn có chắc muốn xóa toàn bộ dữ liệu?")
                    .setPositiveButton("Có", (d, w) -> {
                        db.resetDatabase();
                        loadData();
                        Toast.makeText(this, "Database đã reset.", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Không", null)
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
                .setTitle("Xóa chuyến đi")
                .setMessage("Xóa: " + hike.getName() + " ?")
                .setPositiveButton("Xóa", (d, w) -> {
                    db.deleteHike(hike.getId());
                    loadData();
                    Toast.makeText(this, "Đã xóa.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
