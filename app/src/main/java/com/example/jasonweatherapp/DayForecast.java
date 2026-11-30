package com.example.jasonweatherapp;

public class DayForecast {
    private final String dayName;
    private final double averageTemp;

    public DayForecast(String dayName, double averageTemp) {
        this.dayName = dayName;
        this.averageTemp = averageTemp;
    }

    public String getDayName() {
        return dayName;
    }

    public double getAverageTemp() {
        return averageTemp;
    }
}