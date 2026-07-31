package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholderModelDTO {
    private String name;
    private String type;
    private Long date;
    private Long sharesCount;
    private Double hold;
    private Double expected;
    private boolean voteRight;
    private String comment;
}