package com.africinvest.erp.dto.committee;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DealCommitteeDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<CommitteeMeetingGridModelDto> committee;
}