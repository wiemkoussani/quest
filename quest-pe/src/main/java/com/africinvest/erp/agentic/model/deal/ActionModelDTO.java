package com.africinvest.erp.agentic.model.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor


public class ActionModelDTO {
    private Long actionDate;
    private String note;
    private List<String> owners;
    private String comment;
    private float progress;
}
