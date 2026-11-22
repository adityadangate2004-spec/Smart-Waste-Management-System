package com.example.smartwaste;

public class Vehicle {

    String vehicle_id;
    String vehicle_number;
    String driver_name;
    String driver_contact;
    String area;
    String status;
    String last_updated;

    public Vehicle(String vehicle_id, String vehicle_number, String driver_name,
                   String driver_contact, String area, String status, String last_updated) {

        this.vehicle_id = vehicle_id;
        this.vehicle_number = vehicle_number;
        this.driver_name = driver_name;
        this.driver_contact = driver_contact;
        this.area = area;
        this.status = status;
        this.last_updated = last_updated;
    }

    public String getVehicle_id() {
        return vehicle_id;
    }

    public String getVehicle_number() {
        return vehicle_number;
    }

    public String getDriver_name() {
        return driver_name;
    }

    public String getDriver_contact() {
        return driver_contact;
    }

    public String getArea() {
        return area;
    }

    public String getStatus() {
        return status;
    }

    public String getLast_updated() {
        return last_updated;
    }
}