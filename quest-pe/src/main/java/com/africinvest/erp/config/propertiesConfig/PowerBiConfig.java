package com.africinvest.erp.config.propertiesConfig;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "powerbi")
public class PowerBiConfig {
    private String masterUsername;
    private String masterPassword;
}