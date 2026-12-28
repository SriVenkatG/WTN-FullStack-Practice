package com.wayline.booking;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class BookingJobs {
    private static final Logger log=LoggerFactory.getLogger(BookingJobs.class);
    private final BookingService bookings;private final OutboxRepository outbox;private final KafkaTemplate<String,String> kafka;
    BookingJobs(BookingService bookings,OutboxRepository outbox,KafkaTemplate<String,String> kafka){this.bookings=bookings;this.outbox=outbox;this.kafka=kafka;}
    @Scheduled(fixedDelay=30000) void expire(){bookings.expireHolds();}
    @Scheduled(fixedDelay=3000) @Transactional
    public void publish(){
        for(OutboxEvent event:outbox.findTop20ByPublishedAtIsNullOrderByCreatedAtAsc()){
            try{kafka.send("wayline.booking.events",event.id,event.payload).get(8,TimeUnit.SECONDS);event.publishedAt=Instant.now();log.info("Published {} {}",event.eventType,event.id);}
            catch(Exception e){log.warn("Outbox delivery will retry: {}",e.getMessage());break;}
        }
    }
}
@Configuration
class KafkaTopics {
    @Bean NewTopic bookingEvents(){return TopicBuilder.name("wayline.booking.events").partitions(1).replicas(1).build();}
}
