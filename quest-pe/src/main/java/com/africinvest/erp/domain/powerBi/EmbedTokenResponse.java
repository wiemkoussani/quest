package com.africinvest.erp.domain.powerBi;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EmbedTokenResponse {
    private String token;
    private String embedUrl;
    private String reportId;
    private String expiration;
}