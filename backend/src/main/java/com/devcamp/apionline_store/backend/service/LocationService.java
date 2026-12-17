package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.common.LocationDto;
import com.devcamp.apionline_store.backend.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LocationService {

    private final RestClient client;
    private final Map<String, List<LocationDto>> cache = new ConcurrentHashMap<>();

    public LocationService(@Value("${app.location.base-url}") String baseUrl) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    public List<LocationDto> getProvinces() {
        return cache.computeIfAbsent("provinces", key -> {
            try {
                List<Map<String, Object>> body = client.get().uri("/p/")
                        .retrieve()
                        .body(new ParameterizedTypeReference<>() {
                        });
                return toList(body);
            } catch (Exception e) {
                throw unavailable(e);
            }
        });
    }

    public List<LocationDto> getDistricts(Long provinceCode) {
        return cache.computeIfAbsent("districts-" + provinceCode, key -> {
            try {
                Map<String, Object> body = client.get().uri("/p/{code}?depth=2", provinceCode)
                        .retrieve().body(new ParameterizedTypeReference<>() {
                        });
                return toList(body == null ? null : body.get("districts"));
            } catch (Exception e) {
                throw unavailable(e);
            }
        });
    }

    public List<LocationDto> getWards(Long districtCode) {
        return cache.computeIfAbsent("wards-" + districtCode, key -> {
            try {
                Map<String, Object> body = client.get().uri("/d/{code}?depth=2", districtCode)
                        .retrieve().body(new ParameterizedTypeReference<>() {
                        });
                return toList(body == null ? null : body.get("wards"));
            } catch (Exception e) {
                throw unavailable(e);
            }
        });
    }

    private ApiException unavailable(Exception cause) {
        return new ApiException(org.springframework.http.HttpStatus.BAD_GATEWAY,
                "Không tải được dữ liệu địa chỉ, vui lòng thử lại sau");
    }

    @SuppressWarnings("unchecked")
    private List<LocationDto> toList(Object raw) {
        if (!(raw instanceof List<?> list)) {
            return List.of();
        }
        List<LocationDto> result = new ArrayList<>();
        for (Object item : list) {
            if (item instanceof Map<?, ?> map) {
                Object code = map.get("code");
                Object name = map.get("name");
                if (code instanceof Number number && name != null) {
                    result.add(new LocationDto(number.longValue(), String.valueOf(name)));
                }
            }
        }
        return List.copyOf(result);
    }
}
