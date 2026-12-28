package com.wayline.auth;
import com.wayline.shared.*;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AuthServiceTest {
    @Mock AccountRepository accounts;@Mock PasswordEncoder encoder;@Mock JwtService jwt;@Mock ServiceClient services;
    @InjectMocks AuthService auth;
    private AutoCloseable mocks;
    private final String testPassword=java.util.UUID.randomUUID().toString();
    @BeforeEach void setup(){mocks=MockitoAnnotations.openMocks(this);}
    @AfterEach void cleanup() throws Exception{mocks.close();}
    @Test void registrationUsesPassengerRoleAndEncodedPassword(){
        when(encoder.encode(testPassword)).thenReturn("hashed");when(jwt.issue(any())).thenReturn("access-token");
        AuthService.Session s=auth.register("Ravi","RAVI@example.com","9876543210",testPassword);
        assertEquals("PASSENGER",s.role());assertEquals("ravi@example.com",s.email());
        ArgumentCaptor<Account> arg=ArgumentCaptor.forClass(Account.class);verify(accounts).saveAndFlush(arg.capture());assertEquals("hashed",arg.getValue().passwordHash);
        verify(services).post(eq("passenger-service"),eq("/internal/passengers"),any(),eq(Map.class));
    }
    @Test void duplicateEmailRejected(){when(accounts.existsByEmail("a@b.com")).thenReturn(true);assertThrows(ApiError.class,()->auth.register("A","a@b.com","9876543210",testPassword));verifyNoInteractions(services);}
    @Test void wrongPasswordRejected(){
        when(accounts.findByEmail("a@b.com")).thenReturn(Optional.of(new Account("1","A","a@b.com","hash","PASSENGER")));
        assertEquals(401,assertThrows(ApiError.class,()->auth.login("a@b.com","incorrect")).status().value());
    }
}
