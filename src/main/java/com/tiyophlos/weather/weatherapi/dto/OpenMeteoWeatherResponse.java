package com.tiyophlos.weather.weatherapi.dto;

import java.io.Serializable;

public class OpenMeteoWeatherResponse implements Serializable {

    private CurrentWeather current_weather;

    public CurrentWeather getCurrent_weather() {
        return current_weather;
    }

    public static class CurrentWeather {
        private double temperature;
        private int weathercode;

        public double getTemperature() {
            return temperature;
        }

        public int getWeathercode() {
            return weathercode;
        }
    }
}

