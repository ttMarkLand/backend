package com.example.demo.domain.counselor.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "support.closure")
public class SupportClosureProperties {
    private int rollingDays = 90;
    private String cron = "0 5 0 * * *";

    private HolidayApi holidayApi = new HolidayApi();

    @Getter @Setter
    public static class HolidayApi {
        private String baseUrl;
        private String serviceKey;
    }
}
