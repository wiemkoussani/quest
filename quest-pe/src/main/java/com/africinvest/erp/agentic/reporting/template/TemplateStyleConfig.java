package com.africinvest.erp.agentic.reporting.template;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class TemplateStyleConfig {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("primaryColor")
    private String primaryColor;

    @JsonProperty("accentColor")
    private String accentColor;

    @JsonProperty("backgroundColor")
    private String backgroundColor;

    @JsonProperty("textColor")
    private String textColor;

    @JsonProperty("headingFont")
    private String headingFont;

    @JsonProperty("bodyFont")
    private String bodyFont;

    @JsonProperty("layoutStyle")
    private String layoutStyle;

    public static TemplateStyleConfig fromTemplate(ReportTemplate template) {
        return new TemplateStyleConfig(
            template.getId(),
            template.getName(),
            template.getDescription(),
            template.getPrimaryColor(),
            template.getAccentColor(),
            template.getBackgroundColor(),
            template.getTextColor(),
            template.getHeadingFont(),
            template.getBodyFont(),
            template.getLayoutStyle()
        );
    }
}
