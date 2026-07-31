package com.africinvest.erp.config.propertiesConfig;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ai.default")
public class AiProperties {

    private String smartModel;
    private String fastModel;
    private String formatterModel ;
    private String monitoringModel;
    private Double temperature;
    private Double topP;
    private Integer topK;
}
