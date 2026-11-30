package com.example.middle.model;

import java.io.Serializable;
import java.util.ArrayList;

public class RuteOrang implements Serializable {
    public int total;                  // menit, dari stasiun asal sampai tempat
    public ArrayList<Langkah> langkah = new ArrayList<>();
}