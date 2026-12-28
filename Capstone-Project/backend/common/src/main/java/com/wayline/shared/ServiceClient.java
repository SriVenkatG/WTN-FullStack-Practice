package com.wayline.shared;

import java.time.Duration;
import java.net.http.HttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class ServiceClient {
    private static final Logger log=LoggerFactory.getLogger(ServiceClient.class);
    private final LoadBalancerClient discovery;
    private final CircuitBreakerFactory<?,?> breakers;
    private final RestClient client;
    private final String key;
    public ServiceClient(LoadBalancerClient discovery,CircuitBreakerFactory<?,?> breakers,@Value("${wayline.internal.key}") String key){
        this.discovery=discovery; this.breakers=breakers;this.key=key;
        JdkClientHttpRequestFactory factory=new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build());
        factory.setReadTimeout(Duration.ofSeconds(7));
        client=RestClient.builder().requestFactory(factory).build();
    }
    private String url(String service,String path) {
        ServiceInstance target=discovery.choose(service);
        if(target==null) throw ApiError.unavailable(service+" is temporarily unavailable.");
        return target.getUri()+path;
    }
    public <T> T get(String service,String path,Class<T> type) {
        return execute(service,()->client.get().uri(url(service,path)).header("X-Internal-Key",key).retrieve().body(type));
    }
    public <T> T post(String service,String path,Object body,Class<T> type) {
        return execute(service,()->client.post().uri(url(service,path)).header("X-Internal-Key",key).body(body).retrieve().body(type));
    }
    private <T> T execute(String service,java.util.function.Supplier<T> operation){
        return breakers.create(service).run(()->{
            try{return operation.get();}
            catch(RestClientResponseException e){ if(e.getStatusCode().is4xxClientError()) throw new ApiError(HttpStatus.valueOf(e.getStatusCode().value()),service+" rejected the request.");throw e;}
        },error->{
            if(error instanceof ApiError e)throw e;
            log.warn("Call to {} failed: {}",service,error.getMessage());
            throw ApiError.unavailable(service+" is temporarily unavailable. Please retry.");
        });
    }
}
