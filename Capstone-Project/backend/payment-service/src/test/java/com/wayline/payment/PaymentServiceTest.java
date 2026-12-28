package com.wayline.payment;
import com.wayline.shared.ApiError;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class PaymentServiceTest {
    @Mock PaymentRepository repository;@InjectMocks PaymentService payments;
    private AutoCloseable mocks;
    @BeforeEach void setup(){mocks=MockitoAnnotations.openMocks(this);}
    @AfterEach void close() throws Exception{mocks.close();}
    @Test void successfulChargeAndIdempotentRetry(){
        when(repository.lock("WL-1")).thenReturn(Optional.empty());when(repository.save(any())).thenAnswer(i->i.getArgument(0));
        PaymentRecord p=payments.charge("WL-1","p1",new BigDecimal("500"),"UPI",true);
        assertEquals("SUCCESS",p.status);assertTrue(p.transactionReference.startsWith("TEST-PAY-"));
        when(repository.lock("WL-1")).thenReturn(Optional.of(p));
        assertSame(p,payments.charge("WL-1","p1",new BigDecimal("500"),"UPI",true));verify(repository,times(1)).save(any());
    }
    @Test void declinedPaymentCanRetry(){when(repository.lock("WL-2")).thenReturn(Optional.empty());when(repository.save(any())).thenAnswer(i->i.getArgument(0));PaymentRecord p=payments.charge("WL-2","p1",new BigDecimal("500"),"CARD",false);assertEquals("FAILED",p.status);when(repository.lock("WL-2")).thenReturn(Optional.of(p));assertEquals("SUCCESS",payments.charge("WL-2","p1",new BigDecimal("500"),"CARD",true).status);}
    @Test void refundIsIdempotent(){PaymentRecord p=new PaymentRecord();p.status="SUCCESS";when(repository.lock("WL-3")).thenReturn(Optional.of(p));assertEquals("REFUNDED",payments.refund("WL-3").status);String first=p.refundReference;assertEquals(first,payments.refund("WL-3").refundReference);}
    @Test void refundFailedPaymentRejected(){PaymentRecord p=new PaymentRecord();p.status="FAILED";when(repository.lock("WL-4")).thenReturn(Optional.of(p));assertThrows(ApiError.class,()->payments.refund("WL-4"));}
}
