package com.africinvest.erp.service.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.ExtractedEntities;

public interface IEntityExtractorService {

    ExtractedEntities extract(String subject);
}
