package org.example;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PrisData {
    @JsonProperty("SEK_per_kWh")
    private double sekPerKWh;

    @JsonProperty("time_start")
    private String timeStart;

    public double getSekPerKWh() { return sekPerKWh; }
    public double getOrenPerKWh() { return sekPerKWh * 100; }

    public String getTimme() {
        if (timeStart != null && timeStart.length() >= 13) {
            return timeStart.substring(11, 13);
        }
        return "00";
    }
}
