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
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String[] WEEKDAY_NAMES = {
            "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        new Thread(() -> {
            try {
                String rawJson = fetchRawJson();
                List<DayForecast> forecasts = computeDailyForecasts(rawJson);
                runOnUiThread(() -> displayForecast(forecasts));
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

    private List<DayForecast> computeDailyForecasts(String rawJson) throws Exception {
        JSONObject root = new JSONObject(rawJson);
        JSONObject hourly = root.getJSONObject("hourly");
        JSONArray times = hourly.getJSONArray("time");
        JSONArray temps = hourly.getJSONArray("temperature_2m");

        Map<String, List<Double>> dayToTemps = new LinkedHashMap<>();
        for (int i = 0; i < times.length(); i++) {
            String date = times.getString(i).substring(0, 10);
            double temp = temps.getDouble(i);
            dayToTemps.computeIfAbsent(date, k -> new ArrayList<>()).add(temp);
        }

        List<DayForecast> result = new ArrayList<>();
        for (Map.Entry<String, List<Double>> entry : dayToTemps.entrySet()) {
            if (result.size() >= 7) break;

            String date = entry.getKey();
            List<Double> readings = entry.getValue();

            double sum = 0;
            for (double t : readings) {
                sum += t;
            }
            double average = sum / readings.size();

            result.add(new DayForecast(weekdayNameFor(date), average));
        }
        return result;
    }

    private String weekdayNameFor(String isoDate) {
        String[] parts = isoDate.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int day = Integer.parseInt(parts[2]);

        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, day); // Calendar months are 0-indexed
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK); // 1 = Sunday, 7 = Saturday
        return WEEKDAY_NAMES[dayOfWeek - 1];
    }
    private String emojiForTemp(double tempF) {
        if (tempF < 50) {
            return "❄️";
        } else if (tempF < 70) {
            return "⛅";
        } else {
            return "☀️";
        }
    }
    private void displayForecast(List<DayForecast> forecasts) {
        int[] nameIds = {
                R.id.day1_name, R.id.day2_name, R.id.day3_name, R.id.day4_name,
                R.id.day5_name, R.id.day6_name, R.id.day7_name
        };
        int[] tempIds = {
                R.id.day1_temp, R.id.day2_temp, R.id.day3_temp, R.id.day4_temp,
                R.id.day5_temp, R.id.day6_temp, R.id.day7_temp
        };

        for (int i = 0; i < nameIds.length; i++) {
            TextView nameView = findViewById(nameIds[i]);
            TextView tempView = findViewById(tempIds[i]);
            if (i < forecasts.size()) {
                DayForecast forecast = forecasts.get(i);
                nameView.setText(emojiForTemp(forecast.getAverageTemp()) + " " + forecast.getDayName());
                tempView.setText(String.format("%.1f°F", forecast.getAverageTemp()));
            } else {
                nameView.setText("");
                tempView.setText("");
            }
        }
    }
}