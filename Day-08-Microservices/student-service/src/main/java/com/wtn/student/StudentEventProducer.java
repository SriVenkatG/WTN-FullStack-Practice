package com.wtn.student;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
@Component @ConditionalOnProperty(name="lab.kafka.enabled",havingValue="true")
public class StudentEventProducer {
    private final KafkaTemplate<String,String> kafka;
    private final ObjectMapper mapper;
    public StudentEventProducer(KafkaTemplate<String,String> kafka,ObjectMapper mapper){this.kafka=kafka;this.mapper=mapper;}
    @Bean NewTopic studentEvents(){return TopicBuilder.name("student-events").partitions(1).replicas(1).build();}
    public void registered(Student student){
        try{
            String message=mapper.writeValueAsString(Map.of("type","STUDENT_REGISTERED","studentId",student.studentId,"name",student.studentName));
            kafka.send("student-events",student.studentId.toString(),message)
                .whenComplete((r,e)->{if(e!=null)System.err.println("Kafka send failed: "+e.getMessage());});
        }catch(Exception e){System.err.println("Kafka event not published: "+e.getMessage());}
    }
}
