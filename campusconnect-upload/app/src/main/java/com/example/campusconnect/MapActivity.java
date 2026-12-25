package com.example.campusconnect;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;

import com.example.campusconnect.databinding.ActivityMapBinding;

/** Campus map using OpenStreetMap + Leaflet (no API key needed). */
public class MapActivity extends ToolActivity {

    // SZABIST Islamabad, H-8/4
    private static final double LAT = 33.6771812;
    private static final double LNG = 73.0680618;

    private ActivityMapBinding binding;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setUpScreen(binding.getRoot(), binding.toolbarTool);

        binding.webMap.getSettings().setJavaScriptEnabled(true);
        String html = "<!DOCTYPE html><html><head>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'>"
                + "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>"
                + "<style>html,body,#map{height:100%;margin:0}</style></head>"
                + "<body><div id='map'></div><script>"
                + "var p=[" + LAT + "," + LNG + "];"
                + "var m=L.map('map').setView(p,16);"
                + "L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',"
                + "{maxZoom:19,attribution:'&copy; OpenStreetMap contributors'}).addTo(m);"
                + "L.marker(p).addTo(m).bindPopup('SZABIST Islamabad').openPopup();"
                + "</script></body></html>";
        // The base URL gives tile requests the referrer OpenStreetMap asks for.
        binding.webMap.loadDataWithBaseURL(
                "https://github.com/abdulshakoor6437/Campus_Connect_MA/", html, "text/html", "UTF-8", null);

        binding.btnOpenMaps.setOnClickListener(v -> {
            Uri geo = Uri.parse("geo:" + LAT + "," + LNG + "?q=" + LAT + "," + LNG + "(SZABIST Islamabad)");
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, geo));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, R.string.err_no_app, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        binding.webMap.destroy();
        super.onDestroy();
    }
}
