package com.example.pathfinder.util;

import android.content.Context;
import android.database.Cursor;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import com.example.pathfinder.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class TwoLineList {

    public static List<String> show(Context context, ListView list, Cursor cursor) {
        int[] rest = new int[cursor.getColumnCount() - 1];
        for (int i = 0; i < rest.length; i++) rest[i] = i + 1;
        return show(context, list, cursor, 0, rest);
    }

    public static List<String> show(Context context, ListView list, Cursor cursor, int titleColumn, int... subtitleColumns) {
        List<Map<String, String>> rows = new ArrayList<>();
        List<String> titles = new ArrayList<>();
        while (cursor.moveToNext()) {
            StringBuilder subtitle = new StringBuilder();
            for (int column : subtitleColumns) {
                String value = cursor.getString(column);
                if (value == null || value.isEmpty()) continue;
                if (subtitle.length() > 0) subtitle.append(" - ");
                subtitle.append(value);
            }
            Map<String, String> row = new HashMap<>();
            row.put("title", cursor.getString(titleColumn));
            row.put("subtitle", subtitle.toString());
            rows.add(row);
            titles.add(cursor.getString(titleColumn));
        }
        cursor.close();
        list.setAdapter(new SimpleAdapter(context, rows, R.layout.list_item,
                new String[]{"title", "subtitle"}, new int[]{android.R.id.text1, android.R.id.text2}));
        return titles;
    }
}
