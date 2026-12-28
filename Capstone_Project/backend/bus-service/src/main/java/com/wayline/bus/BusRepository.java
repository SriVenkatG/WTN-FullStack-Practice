package com.wayline.bus;
import org.springframework.data.jpa.repository.JpaRepository;
interface BusRepository extends JpaRepository<Bus,Long>{
    java.util.List<Bus> findByOperatorId(Long operatorId);
}
