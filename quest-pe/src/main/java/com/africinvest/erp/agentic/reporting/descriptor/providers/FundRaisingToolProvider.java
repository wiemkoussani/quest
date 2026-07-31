package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.fundRaisingTool.IFundRaisingTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class FundRaisingToolProvider implements ReportingToolProvider {

    private final IFundRaisingTool fundRaisingTool;

    public FundRaisingToolProvider(IFundRaisingTool fundRaisingTool) {
        this.fundRaisingTool = fundRaisingTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.FUNDRAISING);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ fundRaisingTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ IFundRaisingTool.class };
    }
}
