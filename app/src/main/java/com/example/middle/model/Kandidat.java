package com.example.middle.model;

import java.io.Serializable;

public class Kandidat implements Serializable {
    public String nama;
    public String area;
    public String tipe;     // Kafe / Restoran / Mall / Taman
    public double lat;
    public double lon;
    public int[] menit;     // waktu tempuh tiap orang
    public double rata;
    public int selisih;
    public int skor;
    public RuteOrang[] rute;   // rute tiap orang ke tempat ini
}