package com.africinvest.erp.agentic.model.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter@Setter
@AllArgsConstructor

public class DealWorkflowDetailsWrapperModelDTO {
    private List<DealWorkflowDetailsModelDTO> ongoing;
    private List<DealWorkflowDetailsModelDTO> validated;
}
