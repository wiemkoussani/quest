package com.africinvest.erp.agentic.model.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class InvestmentTimelineDTO {
    private Date date;
    private String keyLabel;

}
