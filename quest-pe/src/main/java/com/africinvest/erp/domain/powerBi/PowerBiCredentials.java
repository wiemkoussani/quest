package com.africinvest.erp.domain.powerBi;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PowerBiCredentials {

    private String tenantId;
    private String clientId;
    private String secret;
    public String workspaceId;
    private String reportId;
}
