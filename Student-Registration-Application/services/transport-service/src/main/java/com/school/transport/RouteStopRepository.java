package com.school.transport;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface RouteStopRepository extends JpaRepository<RouteStopEntity,String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from RouteStopEntity s where s.vehicleId = :vehicleId order by s.stopId")
    java.util.List<RouteStopEntity> findVehicleStopsLocked(@Param("vehicleId") String vehicleId);
}
