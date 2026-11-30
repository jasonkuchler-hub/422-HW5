package com.example.jasonweatherapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        new Thread(() -> {
            try {
                String rawJson = fetchRawJson();
                List<String> dailyAverages = computeDailyAverages(rawJson);
                runOnUiThread(() -> displayForecast(dailyAverages));
            } catch (Exception e) {
                Log.e("Weather", "Failed to fetch/parse data", e);
            }
        }).start();
    }

    private String fetchRawJson() throws Exception {
        URL url = new URL("https://api.open-meteo.com/v1/forecast?latitude=30.28&longitude=-97.76&hourly=temperature_2m&temperature_unit=fahrenheit");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            result.append(line);
        }
        reader.close();
        return result.toString();
    }

    private List<String> computeDailyAverages(String rawJson) throws Exception {
        JSONObject root = new JSONObject(rawJson);
        JSONObject hourly = root.getJSONObject("hourly");
        JSONArray times = hourly.getJSONArray("time");
        JSONArray temps = hourly.getJSONArray("temperature_2m");

        // Group every hourly reading by its date (the first 10 characters
        // of an ISO-8601 timestamp like "2026-11-30T14:00" is "2026-11-30").
        // LinkedHashMap preserves the order days are first encountered,
        // so the result comes out in chronological order automatically.
        Map<String, List<Double>> dayToTemps = new LinkedHashMap<>();
        for (int i = 0; i < times.length(); i++) {
            String date = times.getString(i).substring(0, 10);
            double temp = temps.getDouble(i);
            dayToTemps.computeIfAbsent(date, k -> new ArrayList<>()).add(temp);
        }

        List<String> result = new ArrayList<>();
        for (Map.Entry<String, List<Double>> entry : dayToTemps.entrySet()) {
            if (result.size() >= 7) break; // only need the upcoming week

            String date = entry.getKey();
            List<Double> readings = entry.getValue();

            double sum = 0;
            for (double t : readings) {
                sum += t;
            }
            double average = sum / readings.size();

            result.add(date + ": " + String.format("%.1f", average) + "°F");
        }
        return result;
    }

    private void displayForecast(List<String> dailyAverages) {
        int[] textViewIds = {
                R.id.day1, R.id.day2, R.id.day3, R.id.day4,
                R.id.day5, R.id.day6, R.id.day7
        };

        for (int i = 0; i < textViewIds.length; i++) {
            TextView textView = findViewById(textViewIds[i]);
            if (i < dailyAverages.size()) {
                textView.setText(dailyAverages.get(i));
            } else {
                textView.setText(""); // no data for this slot
            }
        }
    }
}