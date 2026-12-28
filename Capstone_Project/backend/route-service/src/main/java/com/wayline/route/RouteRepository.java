package com.wayline.route;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
interface RouteRepository extends JpaRepository<Route,Long>{
    List<Route> findByOriginIgnoreCaseAndDestinationIgnoreCaseAndActiveTrue(String origin,String destination);
    List<Route> findByActiveTrue();
}
