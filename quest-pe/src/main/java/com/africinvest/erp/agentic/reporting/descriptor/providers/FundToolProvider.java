package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.fundTool.IFundSearchTool;
import com.africinvest.erp.agentic.tool.fundTool.IFundTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class FundToolProvider implements ReportingToolProvider {

    private final IFundTool fundTool;
    private final IFundSearchTool fundSearchTool;

    public FundToolProvider(IFundTool fundTool, IFundSearchTool fundSearchTool) {
        this.fundTool = fundTool;
        this.fundSearchTool = fundSearchTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.FUND, AgentName.COMPANY, AgentName.INVESTOR, AgentName.PORTFOLIO);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ fundTool, fundSearchTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ IFundTool.class };
    }
}
