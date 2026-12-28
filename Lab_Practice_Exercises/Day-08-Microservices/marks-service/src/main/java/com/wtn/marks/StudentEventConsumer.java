package com.wtn.marks;
import org.springframework.stereotype.Component;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
@Component @ConditionalOnProperty(name="lab.kafka.enabled",havingValue="true")
public class StudentEventConsumer {
    private final NotificationRepository repository;
    private final ObjectMapper mapper;
    public StudentEventConsumer(NotificationRepository repository,ObjectMapper mapper){this.repository=repository;this.mapper=mapper;}
    @KafkaListener(topics="student-events",groupId="marks-group")
    public void consume(String event) throws Exception{
        var data=mapper.readTree(event);
        if(!"STUDENT_REGISTERED".equals(data.path("type").asText()))return;
        Notification notice=new Notification();
        notice.studentId=data.path("studentId").asLong();
        notice.message="Registered: "+data.path("name").asText();
        repository.save(notice);
        System.out.println(notice.message);
    }
}
