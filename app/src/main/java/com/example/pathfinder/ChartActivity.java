package com.example.pathfinder;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.example.pathfinder.constant.SQLCommand;
import com.example.pathfinder.util.DBOperator;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class ChartActivity extends Activity {

    private static final int MAX_LABEL = 28;

    private HorizontalBarChart chart;
    private final List<String> chartNames = new ArrayList<>();
    private final List<List<String>> chartLabels = new ArrayList<>();
    private final List<List<Integer>> chartValues = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);
        chart = findViewById(R.id.chart);
        Spinner chartSpinner = findViewById(R.id.chart_spinner);

        loadRegions();
        loadSchools();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, chartNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        chartSpinner.setAdapter(adapter);
        chartSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                draw(chartLabels.get(position), chartValues.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadRegions() {
        List<String> regions = new ArrayList<>();
        List<Integer> centers = new ArrayList<>();
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q13);
        while (cursor.moveToNext()) {
            regions.add(cursor.getString(0));
            centers.add(cursor.getInt(1));
        }
        cursor.close();
        chartNames.add(getString(R.string.chart_q13_title));
        chartLabels.add(regions);
        chartValues.add(centers);
    }

    private void loadSchools() {
        Cursor cursor = DBOperator.getInstance(this).execQuery(SQLCommand.Q3);
        String current = null;
        while (cursor.moveToNext()) {
            String school = cursor.getString(0);
            if (!school.equals(current)) {
                current = school;
                chartNames.add(getString(R.string.chart_q3_title, school));
                chartLabels.add(new ArrayList<>());
                chartValues.add(new ArrayList<>());
            }
            chartLabels.get(chartLabels.size() - 1).add(cursor.getString(1));
            chartValues.get(chartValues.size() - 1).add(cursor.getInt(2));
        }
        cursor.close();
    }

    private void draw(List<String> labels, List<Integer> values) {
        int n = labels.size();
        List<BarEntry> entries = new ArrayList<>();
        String[] axisLabels = new String[n];
        for (int i = 0; i < n; i++) {
            int row = n - 1 - i;
            entries.add(new BarEntry(i, values.get(row)));
            String label = labels.get(row);
            axisLabels[i] = label.length() > MAX_LABEL ? label.substring(0, MAX_LABEL - 3) + "..." : label;
        }

        BarDataSet set = new BarDataSet(entries, getString(R.string.chart_legend));
        set.setColor(getColor(R.color.wpi_red));
        set.setValueTextSize(12f);
        set.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });
        BarData data = new BarData(set);
        data.setBarWidth(0.7f);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(axisLabels));
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(n);
        xAxis.setDrawGridLines(false);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisLeft().setGranularity(1f);
        chart.getAxisRight().setEnabled(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setExtraRightOffset(16f);
        chart.setFitBars(true);
        chart.setData(data);
        chart.animateY(600);
        chart.invalidate();
    }
}
