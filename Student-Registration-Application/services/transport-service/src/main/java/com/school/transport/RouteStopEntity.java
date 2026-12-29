package com.school.transport;
import jakarta.persistence.*;
@Entity @Table(name="route_stops")
public class RouteStopEntity {
 @Id @Column(name="stop_id",length=64) private String stopId;
 @Column(name="vehicle_id",nullable=false,length=64) private String vehicleId;
 @Column(nullable=false) private String name;
 @Column(name="seat_capacity",nullable=false) private int seatCapacity;
 protected RouteStopEntity(){}
 RouteStopEntity(String id,String vehicle,String name,int capacity){this.stopId=id;this.vehicleId=vehicle;this.name=name;this.seatCapacity=capacity;}
 String getStopId(){return stopId;} String getVehicleId(){return vehicleId;} String getName(){return name;} int getSeatCapacity(){return seatCapacity;}
}
