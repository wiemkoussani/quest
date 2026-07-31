package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class AffiliateDealModelDTO {
    private String name;
    private String activity;
    private Double hold;
    private List<String> boardRepresentatives;
}
