package com.example.moodtracker.ui.body;

import java.util.ArrayList;
import java.util.List;

public class BodySelectionBuffer {
    private static final List<String> selected = new ArrayList<>();

    public static void add(String text) {
        selected.add(text);
    }

    public static List<String> drain() {
        List<String> copy = new ArrayList<>(selected);
        selected.clear();
        return copy;
    }
}