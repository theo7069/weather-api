package com.tiyophlos.weather.weatherapi.dto;

import java.io.Serializable;

public class WeatherResponse implements Serializable {

    private String city;
    private String condition;
    private double temperature;

    public WeatherResponse() {
    }

    public WeatherResponse(String city, String condition, double temperature) {
        this.city = city;
        this.condition = condition;
        this.temperature = temperature;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public String getFormattedTemperature() {
        return temperature + " celsius";
    }
}

