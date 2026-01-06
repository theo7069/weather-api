package com.tiyophlos.weather.weatherapi.dto;

import java.io.Serializable;
import java.util.List;

public class GeocodingResponse implements Serializable {

    private List<Result> results;

    public List<Result> getResults() {
        return results;
    }

    public static class Result {
        private String name;
        private double latitude;
        private double longitude;

        public String getName() {
            return name;
        }

        public double getLatitude() {
            return latitude;
        }

        public double getLongitude() {
            return longitude;
        }
    }
}

