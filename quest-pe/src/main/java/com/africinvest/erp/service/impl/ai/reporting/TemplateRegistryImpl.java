package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.reporting.template.ReportTemplate;
import com.africinvest.erp.agentic.reporting.template.TemplateStyleConfig;
import com.africinvest.erp.service.ai.reporting.ITemplateRegistry;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TemplateRegistryImpl implements ITemplateRegistry {

    @Override
    public List<TemplateStyleConfig> getAllTemplates() {
        return Arrays.stream(ReportTemplate.values())
            .map(TemplateStyleConfig::fromTemplate)
            .collect(Collectors.toList());
    }

    @Override
    public TemplateStyleConfig getTemplate(String templateId) {
        ReportTemplate template = ReportTemplate.findById(templateId);
        return TemplateStyleConfig.fromTemplate(template);
    }
}
