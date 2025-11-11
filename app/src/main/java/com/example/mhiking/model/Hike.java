package com.example.mhiking.model;

public class Hike {
    private long id;
    private String name;
    private String location;
    private String date;
    private String parkingAvailable;
    private double length;
    private String difficulty;
    private String description;
    private String customField1; // e.g., GuideName
    private String customField2; // e.g., HikeType

    // getters & setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getParkingAvailable() { return parkingAvailable; }
    public void setParkingAvailable(String parkingAvailable) { this.parkingAvailable = parkingAvailable; }
    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCustomField1() { return customField1; }
    public void setCustomField1(String customField1) { this.customField1 = customField1; }
    public String getCustomField2() { return customField2; }
    public void setCustomField2(String customField2) { this.customField2 = customField2; }
}
