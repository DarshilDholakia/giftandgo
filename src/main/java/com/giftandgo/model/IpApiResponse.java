package com.giftandgo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Response model from ip-api.com JSON API.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IpApiResponse {

    private String status;
    private String country;
    
    @JsonProperty("countryCode")
    private String countryCode;
    
    private String isp;

    @JsonProperty("org")
    private String organization;

    @JsonProperty("as")
    private String autonomousSystemNumber;

    private String query;
    
    private String message;
}

