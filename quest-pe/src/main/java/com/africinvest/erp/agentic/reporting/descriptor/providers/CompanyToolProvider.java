package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.companyTool.ICompanyTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class CompanyToolProvider implements ReportingToolProvider {

    private final ICompanyTool companyTool;

    public CompanyToolProvider(ICompanyTool companyTool) {
        this.companyTool = companyTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.COMPANY);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ companyTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ ICompanyTool.class };
    }
}
