package com.school.transport;

import com.school.common.ApiException;
import com.school.transport.TransportModels.*;
import java.time.*;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransportService implements ApplicationRunner {
    private final RouteStopRepository stops;
    private final PickupAssignmentRepository assignments;
    public TransportService(RouteStopRepository stops,PickupAssignmentRepository assignments){this.stops=stops;this.assignments=assignments;}
    @Override @Transactional
    public void run(ApplicationArguments args){
        if(stops.count()==0){
            stops.saveAll(List.of(new RouteStopEntity("STOP-001","VEHICLE-001","North Gate",40),
                    new RouteStopEntity("STOP-002","VEHICLE-001","Library Corner",40),
                    new RouteStopEntity("STOP-003","VEHICLE-002","East Park",32)));
        }
    }
    @Transactional(readOnly=true)
    public List<RouteStop> listStops(){return stops.findAll().stream()
            .map(s->new RouteStop(s.getStopId(),s.getVehicleId(),s.getName(),s.getSeatCapacity()))
            .sorted((a,b)->a.stopId().compareTo(b.stopId())).toList();}
    @Transactional
    public PickupResponse updatePickup(String studentId,PickupRequest request){
        if(request.effectiveFrom().isBefore(LocalDate.now()))throw ApiException.badRequest("effectiveFrom cannot be in the past");
        RouteStopEntity stop=stops.findById(request.stopId()).orElseThrow(()->ApiException.notFound("Route stop was not found"));
        stops.findVehicleStopsLocked(stop.getVehicleId());
        long occupancy=assignments.countByVehicleIdAndStatusNot(stop.getVehicleId(),"CANCELLED");
        boolean alreadyOnVehicle=assignments.findById(studentId).map(a->a.getVehicleId().equals(stop.getVehicleId())).orElse(false);
        if(!alreadyOnVehicle && occupancy>=stop.getSeatCapacity())throw ApiException.conflict("Vehicle has no available seats");
        String status=request.effectiveFrom().isAfter(LocalDate.now())?"SCHEDULED":"ACTIVE";
        PickupAssignmentEntity saved=assignments.save(new PickupAssignmentEntity(studentId,request.homeAddress(),
                stop.getStopId(),stop.getVehicleId(),request.effectiveFrom(),status,Instant.now()));
        return response(saved);
    }
    @Transactional(readOnly=true)
    public PickupResponse getPickup(String studentId){return assignments.findById(studentId)
            .map(this::response).orElseThrow(()->ApiException.notFound("Pickup assignment was not found"));}
    private PickupResponse response(PickupAssignmentEntity a){return new PickupResponse(a.getStudentId(),a.getHomeAddress(),
            a.getStopId(),a.getVehicleId(),a.getEffectiveFrom(),a.getStatus(),a.getUpdatedAt());}
}
