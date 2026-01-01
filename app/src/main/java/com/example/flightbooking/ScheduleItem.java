package com.example.flightbooking;

public class ScheduleItem {
    private String flightNumber;
    private String from;
    private String to;
    private String departureTime;
    private String arrivalTime;
    private String frequency;

    public ScheduleItem(String flightNumber, String from, String to, 
                       String departureTime, String arrivalTime, String frequency) {
        this.flightNumber = flightNumber;
        this.from = from;
        this.to = to;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.frequency = frequency;
    }

    public String getFlightNumber() { return flightNumber; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getDepartureTime() { return departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public String getFrequency() { return frequency; }
}

