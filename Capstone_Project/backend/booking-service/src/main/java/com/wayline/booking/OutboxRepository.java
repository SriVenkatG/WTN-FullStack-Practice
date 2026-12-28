package com.wayline.booking;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
interface OutboxRepository extends JpaRepository<OutboxEvent,String>{
    List<OutboxEvent> findTop20ByPublishedAtIsNullOrderByCreatedAtAsc();
}
