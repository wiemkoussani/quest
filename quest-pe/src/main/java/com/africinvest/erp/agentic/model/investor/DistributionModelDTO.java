package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter

public class DistributionModelDTO {
    private String name;
    private Double amount;
    private float percentage;
    private List<DistributionModelDTO> nodes;
}
