package com.example.middle.ui.main;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.middle.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    Fragment fAnalisis, fPeta, fRiwayat, fProfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // padding bawah tidak diatur di sini, tab bawah mengurusnya sendiri
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        // Fragment dibuat sekali supaya isi form Analisis tidak hilang saat pindah tab
        fAnalisis = new AnalisisFragment();
        fPeta = PlaceholderFragment.newInstance("Peta");
        fRiwayat = PlaceholderFragment.newInstance("Riwayat");
        fProfil = PlaceholderFragment.newInstance("Profil");

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_analisis) {
                tampilkan(fAnalisis);
            } else if (id == R.id.nav_peta) {
                tampilkan(fPeta);
            } else if (id == R.id.nav_riwayat) {
                tampilkan(fRiwayat);
            } else if (id == R.id.nav_profil) {
                tampilkan(fProfil);
            }
            return true;
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_analisis);
        }
    }

    private void tampilkan(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.fadein, R.anim.fadeout)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}