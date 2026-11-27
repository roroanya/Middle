package com.example.middle.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import com.example.middle.ui.auth.LoginActivity;
import com.example.middle.R;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashActivity extends AppCompatActivity {

    TextView txtMemuat;
    CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtMemuat = findViewById(R.id.txtMemuat);

        // Hitung mundur 3 detik: tampil 3, 2, 1, lalu pindah ke Login
        timer = new CountDownTimer(3000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int detik = (int) ((millisUntilFinished + 999) / 1000);
                txtMemuat.setText(getString(R.string.memuat, detik));
            }

            @Override
            public void onFinish() {
                Intent in = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(in);
                overridePendingTransition(R.anim.fadein, R.anim.fadeout);
                finish();
            }
        };
        timer.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}