package com.school.transport;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PickupAssignmentRepository extends JpaRepository<PickupAssignmentEntity,String> {
 long countByVehicleIdAndStatusNot(String vehicleId,String status);
}
