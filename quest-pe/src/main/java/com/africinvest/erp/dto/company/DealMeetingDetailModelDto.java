package com.africinvest.erp.dto.company;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import com.africinvest.erp.agentic.model.deal.MeetingModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DealMeetingDetailModelDto {
    private DealDetailsModelDTO deal;
    private List<MeetingModelDTO> meetings;
}
