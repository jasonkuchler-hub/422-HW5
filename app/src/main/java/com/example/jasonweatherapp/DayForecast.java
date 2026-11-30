package com.example.jasonweatherapp;

public class DayForecast {
    private final String dayName;
    private final double averageTemp;
    private final double averageHumidity;
    private final double averageWind;

    public DayForecast(String dayName, double averageTemp, double averageHumidity, double averageWind) {
        this.dayName = dayName;
        this.averageTemp = averageTemp;
        this.averageHumidity = averageHumidity;
        this.averageWind = averageWind;
    }

    public String getDayName() {
        return dayName;
    }

    public double getAverageTemp() {
        return averageTemp;
    }

    public double getAverageHumidity() {
        return averageHumidity;
    }

    public double getAverageWind() {
        return averageWind;
    }
}