package com.africinvest.erp.agentic.reporting.template;

public enum ReportTemplate {
    CORPORATE(
        "corporate",
        "Corporate Professional",
        "Traditional blue/white design with formal sections",
        "#2C3E50",
        "#3498DB",
        "#FFFFFF",
        "#2C3E50",
        "Georgia, 'Times New Roman', serif",
        "'Segoe UI', Arial, sans-serif",
        "spacious"
    ),
    MODERN(
        "modern",
        "Modern Minimal",
        "Clean sans-serif, spacious layout with accent colors",
        "#FFFFFF",
        "#FF6B6B",
        "#F8F9FA",
        "#333333",
        "'Helvetica Neue', Arial, sans-serif",
        "'Helvetica Neue', Arial, sans-serif",
        "spacious"
    ),
    EXECUTIVE(
        "executive",
        "Executive Brief",
        "Condensed format with key metrics highlighted",
        "#1A3B5C",
        "#F39C12",
        "#F5F5F5",
        "#1A3B5C",
        "'Trebuchet MS', Arial, sans-serif",
        "'Calibri', Arial, sans-serif",
        "compact"
    ),
    DATA_FOCUSED(
        "data-focused",
        "Data-Focused",
        "Charts and visuals prominent, infographic style",
        "#2E86AB",
        "#A23B72",
        "#FFFFFF",
        "#2E86AB",
        "Arial, sans-serif",
        "Arial, sans-serif",
        "dense"
    ),
    PE_CLASSIC(
        "pe-classic",
        "PE Classic",
        "Dark header with gold accents, formal data presentation",
        "#1C1C1C",
        "#D4AF37",
        "#FFFFFF",
        "#1C1C1C",
        "'Times New Roman', Georgia, serif",
        "'Calibri', Arial, sans-serif",
        "spacious"
    );

    private final String id;
    private final String name;
    private final String description;
    private final String primaryColor;
    private final String accentColor;
    private final String backgroundColor;
    private final String textColor;
    private final String headingFont;
    private final String bodyFont;
    private final String layoutStyle;

    ReportTemplate(String id, String name, String description, String primaryColor,
                   String accentColor, String backgroundColor, String textColor,
                   String headingFont, String bodyFont, String layoutStyle) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.primaryColor = primaryColor;
        this.accentColor = accentColor;
        this.backgroundColor = backgroundColor;
        this.textColor = textColor;
        this.headingFont = headingFont;
        this.bodyFont = bodyFont;
        this.layoutStyle = layoutStyle;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPrimaryColor() { return primaryColor; }
    public String getAccentColor() { return accentColor; }
    public String getBackgroundColor() { return backgroundColor; }
    public String getTextColor() { return textColor; }
    public String getHeadingFont() { return headingFont; }
    public String getBodyFont() { return bodyFont; }
    public String getLayoutStyle() { return layoutStyle; }

    public static ReportTemplate findById(String id) {
        for (ReportTemplate template : values()) {
            if (template.id.equals(id)) {
                return template;
            }
        }
        return CORPORATE; // default
    }
}
