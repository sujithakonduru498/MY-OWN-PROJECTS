CREATE TABLE route_stops (
    stop_id VARCHAR(64) PRIMARY KEY,
    vehicle_id VARCHAR(64) NOT NULL,
    name VARCHAR(255) NOT NULL,
    seat_capacity INT NOT NULL
);

CREATE TABLE pickup_assignments (
    student_id VARCHAR(36) PRIMARY KEY,
    home_address VARCHAR(1000) NOT NULL,
    stop_id VARCHAR(64) NOT NULL,
    vehicle_id VARCHAR(64) NOT NULL,
    effective_from DATE NOT NULL,
    status VARCHAR(32) NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_pickup_stop FOREIGN KEY (stop_id) REFERENCES route_stops(stop_id)
);
