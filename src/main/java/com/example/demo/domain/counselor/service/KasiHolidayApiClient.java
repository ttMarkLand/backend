package com.example.demo.domain.counselor.service;

import com.example.demo.domain.counselor.config.SupportClosureProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class KasiHolidayApiClient {
    private final SupportClosureProperties props;
    private final ObjectMapper objectMapper;
    private final RestClient restClient = RestClient.create();

    public record HolidayItem(LocalDate date, String name, boolean holiday) {}

    public List<HolidayItem> fetchMonth(YearMonth ym) {
        String solYear = String.valueOf(ym.getYear());
        String solMonth = String.format("%02d", ym.getMonthValue());

        URI uri = UriComponentsBuilder
                .fromHttpUrl(props.getHolidayApi().getBaseUrl())
                .queryParam("ServiceKey", props.getHolidayApi().getServiceKey())
                .queryParam("solYear", solYear)
                .queryParam("solMonth", solMonth)
                .queryParam("numOfRows", "100")
                .queryParam("_type", "json")
                .build(false) // ServiceKey 이중 인코딩 방지
                .toUri();

        String body = restClient.get().uri(uri).retrieve().body(String.class);

        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode header = root.path("response").path("header");
            if (!"00".equals(header.path("resultCode").asText())) {
                throw new IllegalStateException("KASI API error: " + header.path("resultMsg").asText());
            }

            JsonNode itemNode = root.path("response").path("body").path("items").path("item");
            if (itemNode.isMissingNode() || itemNode.isNull()) return List.of();

            List<JsonNode> items = new ArrayList<>();
            if (itemNode.isArray()) itemNode.forEach(items::add);
            else items.add(itemNode);

            DateTimeFormatter ymd = DateTimeFormatter.ofPattern("yyyyMMdd");
            List<HolidayItem> out = new ArrayList<>();

            for (JsonNode n : items) {
                boolean holiday = "Y".equalsIgnoreCase(n.path("isHoliday").asText("N"));
                LocalDate date = LocalDate.parse(n.path("locdate").asText(), ymd);
                String name = n.path("dateName").asText("");
                out.add(new HolidayItem(date, name, holiday));
            }
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse KASI response", e);
        }
    }
}