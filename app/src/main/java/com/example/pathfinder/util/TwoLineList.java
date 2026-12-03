package com.example.pathfinder.util;

import android.content.Context;
import android.database.Cursor;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import com.example.pathfinder.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

// Fills a ListView with the shared row (list_item.xml) and returns every row's column values for tap handlers.
// Rows get an arrow when the list has a tap action, so set the OnItemClickListener first.
public abstract class TwoLineList {

    // First column as the title, the rest as the subtitle
    public static List<String[]> show(Context context, ListView list, Cursor cursor) {
        int[] rest = new int[cursor.getColumnCount() - 1];
        for (int i = 0; i < rest.length; i++) rest[i] = i + 1;
        return show(context, list, cursor, null, 0, rest);
    }

    public static List<String[]> show(Context context, ListView list, Cursor cursor, int titleColumn, int... subtitleColumns) {
        return show(context, list, cursor, null, titleColumn, subtitleColumns);
    }

    // badge gives a row its round icon (a drawable id) or initials (a String); null shows neither
    public static List<String[]> show(Context context, ListView list, Cursor cursor, Function<Cursor, Object> badge,
                                      int titleColumn, int... subtitleColumns) {
        List<Map<String, Object>> rows = new ArrayList<>();
        List<String[]> values = new ArrayList<>();
        Integer arrow = list.getOnItemClickListener() == null ? null : R.drawable.ic_chevron_right;
        while (cursor.moveToNext()) {
            String[] all = new String[cursor.getColumnCount()];
            for (int i = 0; i < all.length; i++) all[i] = cursor.getString(i);
            String[] subtitle = new String[subtitleColumns.length];
            for (int i = 0; i < subtitle.length; i++) subtitle[i] = all[subtitleColumns[i]];
            Object lead = badge == null ? null : badge.apply(cursor);
            Map<String, Object> row = new HashMap<>();
            row.put(lead instanceof Integer ? "icon" : "initials", lead);
            row.put("title", all[titleColumn]);
            row.put("subtitle", Ui.join(" · ", subtitle));
            row.put("arrow", arrow);
            rows.add(row);
            values.add(all);
        }
        cursor.close();
        SimpleAdapter adapter = new SimpleAdapter(context, rows, R.layout.list_item,
                new String[]{"icon", "initials", "title", "subtitle", "arrow"},
                new int[]{android.R.id.icon, R.id.initials, android.R.id.text1, android.R.id.text2, R.id.arrow});
        // Hide the parts a row has nothing for; SimpleAdapter fills the rest as usual
        adapter.setViewBinder((view, data, text) -> {
            view.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
            return text.isEmpty();
        });
        list.setAdapter(adapter);
        return values;
    }

    // "Nancy A. Burnham" -> "NB", for the round badge where a photo would go
    public static String initials(String name) {
        String[] words = name.trim().split("\\s+");
        return (words[0].substring(0, 1) + words[words.length - 1].charAt(0)).toUpperCase(Locale.ROOT);
    }
}
