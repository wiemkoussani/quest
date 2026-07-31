package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.committeeTool.ICommitteeTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class CommitteeToolProvider implements ReportingToolProvider {

    private final ICommitteeTool committeeTool;

    public CommitteeToolProvider(ICommitteeTool committeeTool) {
        this.committeeTool = committeeTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.COMMITTEE);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ committeeTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ ICommitteeTool.class };
    }
}
