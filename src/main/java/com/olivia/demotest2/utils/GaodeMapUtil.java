package com.olivia.demotest2.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

@Component
public class GaodeMapUtil {
    @Value("${gaode.api-key}")
    private String gaodeApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    /**
     * 根据地址获取经纬度
     * @param address 地址（如 "北京市朝阳区阜通东大街6号"）
     * @return 经纬度，格式："经度,纬度"，如果获取失败返回 null
     */
    public String getCoordinatesFromAddress(String address) {
        String url = UriComponentsBuilder.fromHttpUrl("https://restapi.amap.com/v3/geocode/geo")
                .queryParam("address", address)
                .queryParam("key", gaodeApiKey)
                .toUriString();

        Map response = restTemplate.getForObject(url, Map.class);
        if (response != null && "1".equals(response.get("status"))) {
            List<Map> geocodes = (List<Map>) response.get("geocodes");
            if (!geocodes.isEmpty()) {
                return (String) geocodes.get(0).get("location"); // "经度,纬度"
            }
        }
        return null;
    }
}
