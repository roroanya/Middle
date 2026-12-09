package com.example.middle.ui.profil;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;
import android.view.Gravity;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.middle.R;
import com.example.middle.util.Bunyi;
import com.example.middle.util.Sesi;
import com.example.middle.util.Tepi;
import com.google.android.material.button.MaterialButton;

public class BantuanActivity extends AppCompatActivity {

    private VideoView video;
    private MaterialButton btnBunyi;

    private static final String[][] TIM = {
            {"Anastasya Geovani Manurung", "202404560037"},
            {"Linda Wati Purba", "202404560033"},
            {"Oda Kartika Nuring Tyasanti", "202404560028"},
            {"Raden Roro Anindya Anggito Putri", "202404560036"},
            {"Shandy Hatandi", "202404560004"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bantuan);
        Tepi.terapkan(findViewById(R.id.main));

        ((ImageButton) findViewById(R.id.btnKembali)).setOnClickListener(x -> finish());
        video = findViewById(R.id.videoPanduan);
        TextView txtKosong = findViewById(R.id.txtVideoKosong);
        btnBunyi = findViewById(R.id.btnBunyi);

        // Video diambil dari res/raw/panduan.mp4 (kalau belum ada, tampil pesan)
        int res = getResources().getIdentifier("panduan", "raw", getPackageName());
        if (res != 0) {
            video.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + res));
            MediaController mc = new MediaController(this);
            mc.setAnchorView(video);
            video.setMediaController(mc);
            video.seekTo(100);   // tampilkan frame pertama sebagai thumbnail
        } else {
            video.setVisibility(View.GONE);
            txtKosong.setVisibility(View.VISIBLE);
        }

        aturTombolBunyi();
        btnBunyi.setOnClickListener(x -> {
            boolean aktif = !Sesi.bunyi(this);
            Sesi.setBunyi(this, aktif);
            aturTombolBunyi();
            if (aktif) Bunyi.putar(this);   // contoh bunyinya (MediaPlayer)
        });

        isiTim();
    }

    // Daftar tim penyusun (nama + NIM)
    private void isiTim() {
        LinearLayout list = findViewById(R.id.listTim);
        float d = getResources().getDisplayMetrics().density;
        for (String[] t : TIM) {
            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = (int) (8 * d);
            baris.setLayoutParams(lp);

            TextView nama = new TextView(this);
            nama.setText(t[0]);
            nama.setTextSize(13);
            nama.setTextColor(getColor(R.color.text_primary));
            nama.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView nim = new TextView(this);
            nim.setText(t[1]);
            nim.setTextSize(12);
            nim.setTextColor(getColor(R.color.text_secondary));
            nim.setGravity(Gravity.END);

            baris.addView(nama);
            baris.addView(nim);
            list.addView(baris);
        }
    }

    private void aturTombolBunyi() {
        btnBunyi.setText(Sesi.bunyi(this) ? "Aktif" : "Mati");
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (video != null && video.isPlaying()) video.pause();
    }
}