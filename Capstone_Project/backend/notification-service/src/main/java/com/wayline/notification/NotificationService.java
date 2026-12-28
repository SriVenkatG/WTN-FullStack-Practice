package com.wayline.notification;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
class NotificationService {
    private static final Logger log=LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository repository;
    private final ObjectMapper json;
    NotificationService(NotificationRepository repository,ObjectMapper json){this.repository=repository;this.json=json;}
    @KafkaListener(topics="wayline.booking.events",groupId="wayline-notifications")
    @Transactional
    public void receive(String payload) throws Exception{
        Map<?,?> event=json.readValue(payload,Map.class);
        String id=(String)event.get("eventId");if(id==null)throw new IllegalArgumentException("Missing eventId");
        if(repository.existsById(id))return;
        Notification n=new Notification();n.eventId=id;n.passengerId=(String)event.get("passengerId");n.bookingReference=(String)event.get("reference");
        n.type=(String)event.get("type");boolean confirmed="BOOKING_CONFIRMED".equals(n.type);
        n.title=confirmed?"Your journey is confirmed":"Reservation cancelled";
        n.message=confirmed?"Your booking "+n.bookingReference+" for "+event.get("route")+" is ready. Download the e-ticket from My trips.":
            "Booking "+n.bookingReference+" was cancelled."+(event.get("refundReference")!=null?" Test refund: "+event.get("refundReference")+".":"");
        n.createdAt=Instant.now();repository.saveAndFlush(n);log.info("Consumed {} for booking {}",n.type,n.bookingReference);
    }
}
