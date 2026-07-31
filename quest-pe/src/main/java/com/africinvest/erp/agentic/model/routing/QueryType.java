package com.africinvest.erp.agentic.model.routing;

public enum QueryType {

    SEARCH("User wants to find, filter, or list entities by criteria (country, region, sector, status, fund, name, category, type)"),
    DETAIL("User asks for detailed information about a specific named entity (team, fees, documents, metrics, ESG, governance, checklist, activities)"),
    MIXED("User combines both search and detail intent in the same message"),
    ACTION("User wants to perform an action or operation (create, update, delete, export)"),
    GENERAL("Query is a greeting, follow-up, confirmation, or does not fit any specific category");

    private final String description;

    QueryType(String description) {
        this.description = description;
    }

    /**
     * Returns the description of the query type, explaining what each type refers to.
     *
     * @return the query type's description
     */
    public String getDescription() {
        return description;
    }

    public static String formatQueryTypes(){
        StringBuilder typeDescriptions = new StringBuilder();
        for (QueryType type : QueryType.values()) {
            typeDescriptions.append(type.name())
                    .append(": ")
                    .append(type.getDescription())
                    .append("\n");
        }
        return  typeDescriptions.toString();
    }
}
