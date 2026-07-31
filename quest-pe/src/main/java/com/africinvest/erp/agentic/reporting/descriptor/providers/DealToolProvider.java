package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.dealTool.IDealTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DealToolProvider implements ReportingToolProvider {

    private final IDealTool dealTool;

    public DealToolProvider(IDealTool dealTool) {
        this.dealTool = dealTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.DEAL);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ dealTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ IDealTool.class };
    }
}
