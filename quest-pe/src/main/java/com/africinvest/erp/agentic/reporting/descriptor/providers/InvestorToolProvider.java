package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.investorTool.InvestorTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class InvestorToolProvider implements ReportingToolProvider {

    private final InvestorTool investorTool;

    public InvestorToolProvider(InvestorTool investorTool) {
        this.investorTool = investorTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.INVESTOR);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ investorTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ InvestorTool.class };
    }
}
