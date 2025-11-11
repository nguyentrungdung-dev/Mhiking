package com.example.mhiking.model;

public class Observation {
    private long id;
    private long hikeId;
    private String observation;
    private String timeOfObservation;
    private String additionalComments;

    // getters & setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getHikeId() { return hikeId; }
    public void setHikeId(long hikeId) { this.hikeId = hikeId; }
    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }
    public String getTimeOfObservation() { return timeOfObservation; }
    public void setTimeOfObservation(String timeOfObservation) { this.timeOfObservation = timeOfObservation; }
    public String getAdditionalComments() { return additionalComments; }
    public void setAdditionalComments(String additionalComments) { this.additionalComments = additionalComments; }
}
