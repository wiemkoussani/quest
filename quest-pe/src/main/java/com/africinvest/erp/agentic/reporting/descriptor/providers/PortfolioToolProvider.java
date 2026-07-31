package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.portfolioTool.IPortfolioTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class PortfolioToolProvider implements ReportingToolProvider {

    private final IPortfolioTool portfolioTool;

    public PortfolioToolProvider(IPortfolioTool portfolioTool) {
        this.portfolioTool = portfolioTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.PORTFOLIO);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ portfolioTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ IPortfolioTool.class };
    }
}
