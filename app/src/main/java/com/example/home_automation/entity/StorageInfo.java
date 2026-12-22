package com.example.home_automation.entity;

public class StorageInfo {
    private int id;
    private float temperature;
    private float light;
    private String state;
    private String sport;
    private String time;

    public StorageInfo(int id, float temperature, float light, String state, String sport, String time) {
        this.id = id;
        this.temperature = temperature;
        this.light = light;
        this.state = state;
        this.sport = sport;
        this.time = time;
    }

    public StorageInfo() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public float getTemperature() {
        return temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    public float getLight() {
        return light;
    }

    public void setLight(float light) {
        this.light = light;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getSport() {
        return sport;
    }

    public void setSport(String sport) {
        this.sport = sport;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    @Override
    public String toString() {
        return "StorageInfo{" +
                "id=" + id +
                ", temperature=" + temperature +
                ", light=" + light +
                ", state='" + state + '\'' +
                ", sport='" + sport + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
}
