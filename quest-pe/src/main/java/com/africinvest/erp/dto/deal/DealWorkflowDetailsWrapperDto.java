package com.africinvest.erp.dto.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class DealWorkflowDetailsWrapperDto {
    private List<DealWorkfowDetailsDto> ongoingRequests;
    private List<DealWorkfowDetailsDto> validatedRequests;
}
