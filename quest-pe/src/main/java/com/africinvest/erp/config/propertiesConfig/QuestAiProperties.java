package com.africinvest.erp.config.propertiesConfig;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class QuestAiProperties {
    @NotNull
    private String url = "";
    @NotNull
    private String preGeneratedToken;
    @NotNull
    private String vectorStoreId = "";
}
