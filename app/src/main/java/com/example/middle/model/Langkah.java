package com.example.middle.model;

import java.io.Serializable;

// Satu segmen perjalanan: naik KRL/MRT/LRT atau jalan kaki
public class Langkah implements Serializable {
    public String jenis;     // KRL / MRT / LRT / JALAN
    public String lintas;    // nama jalur, atau "Jalan kaki"
    public String dari;
    public String ke;
    public int menit;        // waktu di perjalanan
    public int tunggu;       // waktu menunggu kendaraan
    public double[][] titik; // koordinat {lat, lon} untuk digambar di peta
}