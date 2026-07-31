package com.africinvest.erp.service.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.OutlineDto;
import com.africinvest.erp.agentic.reporting.model.OutlineResponse;

public interface IReportingOutlineService {

    OutlineResponse generateOutline(String subject);

    OutlineResponse editOutline(String prompt, OutlineDto currentOutline);
}
