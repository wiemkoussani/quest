package com.africinvest.erp.agentic.model.visualization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FormattedContent(
        List<Section> sections,
        List<String> suggestions
) {
    public static FormattedContent none() {
        return new FormattedContent(List.of(), List.of());
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
    @JsonSubTypes({
            @JsonSubTypes.Type(value = Section.HeadingMain.class,    name = "heading_main"),
            @JsonSubTypes.Type(value = Section.HeadingSection.class, name = "heading_section"),
            @JsonSubTypes.Type(value = Section.HeadingSub.class,     name = "heading_sub"),
            @JsonSubTypes.Type(value = Section.Paragraph.class,      name = "paragraph"),
            @JsonSubTypes.Type(value = Section.KeyValue.class,       name = "keyvalue"),
            @JsonSubTypes.Type(value = Section.Bullets.class,        name = "bullets"),
            @JsonSubTypes.Type(value = Section.Table.class,          name = "table"),
            @JsonSubTypes.Type(value = Section.Chart.class,          name = "chart"),
            @JsonSubTypes.Type(value = Section.Diagram.class,        name = "diagram"),
            @JsonSubTypes.Type(value = Section.RawHtml.class,        name = "raw_html"),
            @JsonSubTypes.Type(value = Section.NoResults.class,      name = "no_results"),
            @JsonSubTypes.Type(value = Section.Error.class,          name = "error")
    })
    @JsonIgnoreProperties(ignoreUnknown = true)
    public sealed interface Section permits
            Section.HeadingMain, Section.HeadingSection, Section.HeadingSub,
            Section.Paragraph, Section.KeyValue, Section.Bullets,
            Section.Table, Section.Chart, Section.Diagram,
            Section.RawHtml, Section.NoResults, Section.Error {

        record HeadingMain   (String text)                                   implements Section {}
        record HeadingSection(String text)                                   implements Section {}
        record HeadingSub    (String text)                                   implements Section {}
        record Paragraph     (String text)                                   implements Section {}
        record KeyValue      (String label, String value)                    implements Section {}
        record Bullets       (List<String> items)                            implements Section {}
        record Table         (List<String> headers, List<List<String>> rows) implements Section {}
        record Chart         (String chartType, String chartTitle,
                              List<String> labels, List<BigDecimal> values) implements Section {}
        record Diagram       (String diagramType, String mermaidDefinition)  implements Section {}
        record RawHtml       (String html)                                   implements Section {}
        record NoResults     (String explanation, String suggestion)         implements Section {}
        record Error         (String explanation, String suggestion)         implements Section {}
    }
}