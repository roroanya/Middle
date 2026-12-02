package com.example.middle.ui.main;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.middle.R;
import com.example.middle.model.Kandidat;
import com.example.middle.model.Langkah;
import com.example.middle.model.Orang;
import com.example.middle.util.HasilTerakhir;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

public class PetaFragment extends Fragment {

    private static final String[] WARNA = {
            "#0F766E", "#BE185D", "#B45309", "#1D4ED8", "#7E22CE"};

    private WebView web;
    private TextView txtKosong, txtJudul, txtDetail;
    private View kartu;
    private boolean siap = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_peta, container, false);
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        web = view.findViewById(R.id.webPeta);
        txtKosong = view.findViewById(R.id.txtKosong);
        txtJudul = view.findViewById(R.id.txtJudulHasil);
        txtDetail = view.findViewById(R.id.txtDetailHasil);
        kartu = view.findViewById(R.id.kartuHasil);

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String url) {
                siap = true;
                kirimData();
            }
        });
        web.loadDataWithBaseURL("https://middle.local/", bacaAsset("peta_terakhir.html"),
                "text/html", "UTF-8", null);
        isiKartu();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (siap) kirimData();
        isiKartu();
    }

    @Override
    public void onDestroyView() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        siap = false;
        super.onDestroyView();
    }

    private void isiKartu() {
        Kandidat k = HasilTerakhir.kandidat;
        ArrayList<Orang> orang = HasilTerakhir.orang;
        if (k == null || orang == null) {
            kartu.setVisibility(View.GONE);
            txtKosong.setVisibility(View.VISIBLE);
            return;
        }
        txtKosong.setVisibility(View.GONE);
        kartu.setVisibility(View.VISIBLE);
        txtJudul.setText(k.nama + ", " + k.area + " · skor " + Math.round(k.skor));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < orang.size() && i < k.menit.length; i++) {
            if (i > 0) sb.append(" · ");
            sb.append(orang.get(i).nama).append(" ").append(k.menit[i]).append(" mnt");
        }
        txtDetail.setText(sb.toString());
    }

    private void kirimData() {
        if (web == null) return;
        try {
            JSONObject root = new JSONObject();
            JSONArray arrOrang = new JSONArray();
            ArrayList<Orang> orang = HasilTerakhir.orang;
            Kandidat k = HasilTerakhir.kandidat;

            if (orang != null) {
                for (int i = 0; i < orang.size(); i++) {
                    Orang o = orang.get(i);
                    JSONObject jo = new JSONObject();
                    jo.put("nama", o.nama);
                    jo.put("lat", o.lat);
                    jo.put("lon", o.lon);
                    jo.put("warna", WARNA[i % WARNA.length]);
                    arrOrang.put(jo);
                }
            }
            root.put("orang", arrOrang);

            if (k != null) {
                JSONObject jt = new JSONObject();
                jt.put("nama", k.nama);
                jt.put("lat", k.lat);
                jt.put("lon", k.lon);
                root.put("tempat", jt);

                JSONArray arrRute = new JSONArray();
                if (k.rute != null) {
                    for (int i = 0; i < k.rute.length; i++) {
                        if (k.rute[i] == null || k.rute[i].langkah == null) continue;
                        for (Langkah l : k.rute[i].langkah) {
                            if (l.titik == null) continue;
                            JSONObject jr = new JSONObject();
                            JSONArray pts = new JSONArray();
                            for (double[] p : l.titik) {
                                JSONArray pt = new JSONArray();
                                pt.put(p[0]);   // lat
                                pt.put(p[1]);   // lon
                                pts.put(pt);
                            }
                            jr.put("titik", pts);
                            jr.put("warna", WARNA[i % WARNA.length]);
                            jr.put("jalan", "JALAN".equals(String.valueOf(l.jenis)));
                            arrRute.put(jr);
                        }
                    }
                }
                root.put("rute", arrRute);
            }
            web.evaluateJavascript(
                    "setData(JSON.parse(" + JSONObject.quote(root.toString()) + "))", null);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private String bacaAsset(String nama) {
        try (InputStream in = requireContext().getAssets().open(nama)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "<html><body>Gagal memuat peta</body></html>";
        }
    }
}