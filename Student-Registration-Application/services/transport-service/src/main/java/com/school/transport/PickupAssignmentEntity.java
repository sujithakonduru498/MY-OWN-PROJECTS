package com.school.transport;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="pickup_assignments")
public class PickupAssignmentEntity {
 @Id @Column(name="student_id",length=36) private String studentId;
 @Column(name="home_address",nullable=false,length=1000) private String homeAddress;
 @Column(name="stop_id",nullable=false,length=64) private String stopId;
 @Column(name="vehicle_id",nullable=false,length=64) private String vehicleId;
 @Column(name="effective_from",nullable=false) private LocalDate effectiveFrom;
 @Column(nullable=false,length=32) private String status;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 protected PickupAssignmentEntity(){}
 PickupAssignmentEntity(String id,String address,String stop,String vehicle,LocalDate date,String status,Instant at){
  studentId=id;homeAddress=address;stopId=stop;vehicleId=vehicle;effectiveFrom=date;this.status=status;updatedAt=at;
 }
 String getStudentId(){return studentId;} String getHomeAddress(){return homeAddress;} String getStopId(){return stopId;}
 String getVehicleId(){return vehicleId;} LocalDate getEffectiveFrom(){return effectiveFrom;} String getStatus(){return status;}
 Instant getUpdatedAt(){return updatedAt;}
}
