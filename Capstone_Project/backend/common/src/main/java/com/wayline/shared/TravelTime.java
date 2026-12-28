package com.wayline.shared;
import java.time.LocalDateTime;
import java.time.ZoneId;
public final class TravelTime {
    private TravelTime(){}
    public static LocalDateTime now(){return LocalDateTime.now(ZoneId.of("Asia/Kolkata"));}
}
