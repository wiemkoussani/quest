package com.africinvest.erp.dto.fund;

import com.africinvest.erp.agentic.model.deal.ActionModelDTO;
import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.*;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@Data
@NoArgsConstructor

public class DealActionDetailModelDto {
    private DealDetailsModelDTO deal;
    private List<ActionModelDTO> actions;
}
