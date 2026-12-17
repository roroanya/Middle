package com.example.middle.ui.profil;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.middle.R;
import com.example.middle.util.Tepi;

public class BantuanActivity extends AppCompatActivity {

    private VideoView video;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bantuan);
        Tepi.terapkan(findViewById(R.id.main));

        ((ImageButton) findViewById(R.id.btnKembali)).setOnClickListener(x -> finish());
        video = findViewById(R.id.videoPanduan);
        TextView txtKosong = findViewById(R.id.txtVideoKosong);

        // Video diambil dari res/raw/tutorial_penggunaan.mp4 (kalau belum ada, tampil pesan)
        int res = getResources().getIdentifier("tutorial_penggunaan", "raw", getPackageName());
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
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (video != null && video.isPlaying()) video.pause();
    }
}