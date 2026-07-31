package com.africinvest.erp.agentic.agent;

import org.springframework.stereotype.Component;

@Component
public class AgentFactory {

    private final DealAgent dealAgent;
    private final FundAgent fundAgent;
    private final CompanyAgent companyAgent;
    private final GeneralAgent generalAgent;
    private final ContactAgent contactAgent;
    private final PortfolioAgent portfolioAgent;
    private final FundRaisingAgent fundRaisingAgent;
    private final InvestorAgent investorAgent ;
    private final CommitteeAgent committeeAgent;
    private final ComplianceAgent complianceAgent;
    private final ReportAgent reportAgent ;
    private final DocumentAgent documentAgent;

    public AgentFactory(DealAgent dealAgent,
                        FundAgent fundAgent,
                        CompanyAgent companyAgent,
                        GeneralAgent generalAgent,
                        ContactAgent contactAgent,
                        PortfolioAgent portfolioAgent,
                        FundRaisingAgent fundRaisingAgent,
                        InvestorAgent investorAgent,
                        CommitteeAgent committeeAgent ,
                        ComplianceAgent complianceAgent ,
                        ReportAgent reportAgent,
                        @org.springframework.beans.factory.annotation.Autowired(required = false) DocumentAgent documentAgent) {
        this.dealAgent = dealAgent;
        this.fundAgent = fundAgent;
        this.companyAgent = companyAgent;
        this.generalAgent = generalAgent;
        this.contactAgent = contactAgent;
        this.portfolioAgent = portfolioAgent;
        this.fundRaisingAgent = fundRaisingAgent;
        this.investorAgent = investorAgent ;
        this.committeeAgent = committeeAgent;
        this.complianceAgent = complianceAgent;
        this.reportAgent = reportAgent ;
        this.documentAgent = documentAgent;
    }

    public Agent getAgent(AgentName agentName) {
        return switch (agentName) {
            case DEAL -> dealAgent;
            case FUND -> fundAgent;
            case COMPANY -> companyAgent;
            case GENERAL -> generalAgent;
            case CONTACT ->  contactAgent;
            case PORTFOLIO -> portfolioAgent;
            case FUNDRAISING -> fundRaisingAgent;
            case INVESTOR -> investorAgent ;
            case COMMITTEE  -> committeeAgent;
            case COMPLIANCE -> complianceAgent;
            case REPORT -> reportAgent;
            case DOCUMENT -> {
                if (documentAgent == null) {
                    throw new IllegalStateException("Document agent is not enabled. Set ai.rag.enabled=true.");
                }
                yield documentAgent;
            }
        };
    }
}