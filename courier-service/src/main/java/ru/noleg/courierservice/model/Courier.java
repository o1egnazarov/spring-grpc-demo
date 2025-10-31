package ru.noleg.courierservice.model;

public class Courier {
    private String id;
    private String name;
    private boolean available;
    private double latitude;
    private double longitude;

    public Courier() {

    }

    public Courier(String id, String name, boolean available, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.available = available;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}