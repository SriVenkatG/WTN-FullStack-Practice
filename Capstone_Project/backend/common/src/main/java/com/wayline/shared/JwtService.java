package com.wayline.shared;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private final byte[] key;
    private final ObjectMapper json;
    public record User(String id,String email,String name,String role) {}
    public JwtService(@Value("${wayline.jwt.secret}") String secret, ObjectMapper json) {
        if(secret.getBytes(StandardCharsets.UTF_8).length < 32) throw new IllegalArgumentException("JWT_SECRET must contain at least 32 bytes");
        this.key = secret.getBytes(StandardCharsets.UTF_8); this.json=json;
    }
    private String encode(byte[] data) { return ENCODER.encodeToString(data); }
    private byte[] hmac(String data) {
        try { Mac mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(key,"HmacSHA256")); return mac.doFinal(data.getBytes(StandardCharsets.UTF_8)); }
        catch(Exception e) { throw new IllegalStateException("Cannot sign token",e); }
    }
    public String issue(User user) {
        try {
            long now=Instant.now().getEpochSecond();
            String header=encode(json.writeValueAsBytes(Map.of("alg","HS256","typ","JWT")));
            String payload=encode(json.writeValueAsBytes(Map.of("iss","wayline","aud","wayline-api","sub",user.id(),"email",user.email(),"name",user.name(),"role",user.role(),"iat",now,"exp",now+3600)));
            String value=header+"."+payload; return value+"."+encode(hmac(value));
        } catch(Exception e) { throw new IllegalStateException("Cannot issue token",e); }
    }
    public User verify(String token) {
        try {
            if(token.length()>6000) throw new IllegalArgumentException("oversized");
            String[] parts=token.split("\\.",-1);
            if(parts.length!=3||!MessageDigest.isEqual(hmac(parts[0]+"."+parts[1]),DECODER.decode(parts[2]))) throw new IllegalArgumentException("signature");
            Map<String,Object> head=json.readValue(DECODER.decode(parts[0]),new TypeReference<>(){});
            Map<String,Object> claims=json.readValue(DECODER.decode(parts[1]),new TypeReference<>(){});
            if(!"HS256".equals(head.get("alg"))||!"wayline".equals(claims.get("iss"))||!"wayline-api".equals(claims.get("aud"))) throw new IllegalArgumentException("claims");
            long now=Instant.now().getEpochSecond();
            if(((Number)claims.get("exp")).longValue()<=now||((Number)claims.get("iat")).longValue()>now+30) throw new IllegalArgumentException("expired");
            String role=(String)claims.get("role");
            if(!"ADMIN".equals(role)&&!"PASSENGER".equals(role)) throw new IllegalArgumentException("role");
            String id=(String) claims.get("sub"), email=(String)claims.get("email"),name=(String)claims.get("name");
            if(id==null||id.isBlank()||email==null||name==null) throw new IllegalArgumentException("claims");
            return new User(id,email,name,role);
        } catch(Exception e){ throw new IllegalArgumentException("Invalid or expired token"); }
    }
}
