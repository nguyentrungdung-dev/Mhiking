package com.example.mhiking;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    Button btnHikes, btnSearch, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);
        Button btnHikeList = findViewById(R.id.btnHikeList);
        Button btnObservationList = findViewById(R.id.btnObservationList);

        btnLogin.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));
        btnRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        btnHikeList.setOnClickListener(v -> startActivity(new Intent(this, HikeListActivity.class)));
        btnObservationList.setOnClickListener(v -> startActivity(new Intent(this, ObservationListActivity.class)));

    }
}
