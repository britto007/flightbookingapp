package com.example.flightbooking;

public class FlightItem {
    private String flightNumber;
    private String from;
    private String to;
    private String date;
    private String time;

    public FlightItem(String flightNumber, String from, String to, String date, String time) {
        this.flightNumber = flightNumber;
        this.from = from;
        this.to = to;
        this.date = date;
        this.time = time;
    }

    public String getFlightNumber() { return flightNumber; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getDate() { return date; }
    public String getTime() { return time; }
}

