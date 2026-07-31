package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.dto.workflow.StatusModelDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class DealWorkflowHistoryModelDTO {
    List<StatusModelDTO> orderedStatuses;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    //private Map<String, Date> history;
    private Map<String, Date> statusTransitionHistory;

}
