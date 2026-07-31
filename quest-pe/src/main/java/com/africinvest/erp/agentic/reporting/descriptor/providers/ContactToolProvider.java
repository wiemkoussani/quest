package com.africinvest.erp.agentic.reporting.descriptor.providers;

import com.africinvest.erp.agentic.agent.AgentName;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingToolProvider;
import com.africinvest.erp.agentic.tool.contactTool.IContactTool;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ContactToolProvider implements ReportingToolProvider {

    private final IContactTool contactTool;

    public ContactToolProvider(IContactTool contactTool) {
        this.contactTool = contactTool;
    }

    @Override
    public Set<AgentName> supportedAgents() {
        return Set.of(AgentName.CONTACT);
    }

    @Override
    public Object[] tools() {
        return new Object[]{ contactTool };
    }

    @Override
    public Class<?>[] toolClasses() {
        return new Class<?>[]{ IContactTool.class };
    }
}
