package com.africinvest.erp.service.ai.reporting;

import com.africinvest.erp.agentic.reporting.template.TemplateStyleConfig;

import java.util.List;

public interface ITemplateRegistry {
    
    List<TemplateStyleConfig> getAllTemplates();
    
    TemplateStyleConfig getTemplate(String templateId);
}
