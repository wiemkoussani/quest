package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.compliance.ComplianceTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ComplianceToolProvider implements ReportingToolProvider {

    private final ComplianceTool complianceTool;

    public ComplianceToolProvider(ComplianceTool complianceTool) {
        this.complianceTool = complianceTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.COMPLIANCE);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ complianceTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ ComplianceTool.class };
    }
}
