package com.africinvest.erp.agentic.model.portfolio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
public class PortfolioReminderSlimDto {
    private String type;
    private String startDate;
    private String endDate;
    private Integer reminderBefore;
    private String description;

    public PortfolioReminderSlimDto() {
    }
}
