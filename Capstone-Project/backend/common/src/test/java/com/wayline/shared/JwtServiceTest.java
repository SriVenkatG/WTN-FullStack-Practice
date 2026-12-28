package com.wayline.shared;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class JwtServiceTest {
    private final JwtService jwt=new JwtService(java.util.UUID.randomUUID().toString()+java.util.UUID.randomUUID(),new ObjectMapper());
    @Test void signsAndVerifiesRoleAndIdentity(){
        JwtService.User user=new JwtService.User("123","passenger@example.com","Passenger","PASSENGER");
        assertEquals(user,jwt.verify(jwt.issue(user)));
    }
    @Test void rejectsTamperedToken(){
        String token=jwt.issue(new JwtService.User("123","u@example.com","U","PASSENGER"));
        String[] parts=token.split("\\.");
        assertThrows(IllegalArgumentException.class,()->jwt.verify(parts[0]+"."+parts[1]+"A."+parts[2]));
    }
    @Test void rejectsWeakSecret(){assertThrows(IllegalArgumentException.class,()->new JwtService("short",new ObjectMapper()));}
    @Test void rejectsUnknownRole(){assertThrows(IllegalArgumentException.class,()->jwt.verify(jwt.issue(new JwtService.User("123","u@example.com","U","ROOT"))));}
}
