package com.africinvest.erp.agentic.model.routing;

/**
 * Enum representing the fixed AI routing agents for the startup.
 * Each agent has a clear description of the types of questions or tasks it handles.
 */
public enum AgentRoute {

    DEAL("Handles deal-related questions including: searching, details, contracts, negotiations, transactions, approvals, deal status, and related documentation."),

    FUND("Handles all fund-related inquiries such as NAV, portfolio composition, investments, fund performance metrics, and reporting."),

    COMPANY("Handles ALL company-related questions including: listing companies, company names, corporate profiles, organizational structure, subsidiaries, shareholders, committees, governance, company policies, and companies filtered by ANY category (DEAL, INVESTOR, COMPANY, OTHER, GRANT). Also handles all financial queries such as revenue, EBITDA, turnover, net income, assets, financial highlights, capital structure, documents and business metrics."),

    CONTACT("Handles questions about contacts and individuals: searching, details, metadata, relationships, KYC, activities, follow-ups and reminders."),

    GENERAL("Handles greetings, small talk, unclear queries, and anything that cannot be confidently routed to a specific agent."),

    //    PORTFOLIO("Handles portfolio-specific queries including investment lists, portfolio composition, diversification, AUM, IRR, TVPI, fund portfolio deal aggregation, deal affiliates, group legal structure, deal valuations, performance metrics, holdings, and transactions for portfolio deals."),
    PORTFOLIO("Handles investment portfolio analytics and reporting including holdings, composition, diversification, performance metrics (IRR, TVPI, AUM), valuation, exposure analysis, and aggregated investment insights across funds."),
    FUNDRAISING("Handles all system-wide fundraising opportunity queries: listing, filtering, and searching fundraising opportunities across all funds. Use this when the user asks for fundraising opportunities WITHOUT specifying a particular fund name."),

    COMMITTEE("Handles all committee-related questions including: meeting schedules, participants, locations, deals and funds discussed, follow-ups, documents, signatures, and presence forms."),

    REPORT("Handles report generation requests: creating, compiling, or summarizing structured documents from conversation content across all domains. Use this when the user asks to generate a report, summarize discussions, or consolidate information into a document . "),

    DOCUMENT("Handles document content search and Q&A across indexed files. Use when the user asks what a document says, wants information extracted from contracts, memos, reports, or uploaded files, or searches document content by topic. Returns answers with source document names.");
    private final String description;

    AgentRoute(String description) {
        this.description = description;
    }

    /**
     * Returns the description of the agent, explaining what type of questions or tasks it handles.
     *
     * @return the agent's description
     */
    public String getDescription() {
        return description;
    }

    public static String formatRoutes(){
        StringBuilder routeDescriptions = new StringBuilder();
        for (AgentRoute route : AgentRoute.values()) {
            routeDescriptions.append(route.name())
                    .append(": ")
                    .append(route.getDescription())
                    .append("\n");
        }
        return  routeDescriptions.toString();
    }

}