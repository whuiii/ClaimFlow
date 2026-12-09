package com.claims.service.config;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

@Service
public class MarketTimeZoneService {

    private static final Map<String, ZoneId> MARKET_ZONES =
        Map.of(

            "MY", ZoneId.of("Asia/Kuala_Lumpur"),

            "SG", ZoneId.of("Asia/Singapore")
        );

    public ZoneId getZoneId(String market) {

        ZoneId zoneId = MARKET_ZONES.get(market);

        if (zoneId == null) {

            throw new IllegalArgumentException(
                "Unsupported market: " + market
            );
        }

        return zoneId;
    }

    public LocalDate today(String market) {

        return LocalDate.now(getZoneId(market));
    }
}