package com.africinvest.erp.agentic.utils;

import com.africinvest.erp.agentic.model.deal.ChecklistFieldModelDTO;
import com.africinvest.erp.agentic.model.deal.ChecklistSectionModelDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

public final class ChecklistSubmissionParser {

    private static final String ACCORDION = "AccordionComponent";
    private static final String CHECKLIST_ITEM = "ChecklistItem";
    private static final String UPLOAD_FILE = "UploadFileInputComponent";
    private static final String MULTI_TEXT = "MultiInputTextComponent";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ChecklistSubmissionParser() {}

    public static List<ChecklistSectionModelDTO> parse(String definition, String submission) {
        if (definition == null || definition.isBlank()) {
            return List.of();
        }
        try {
            JsonNode definitionRoot = MAPPER.readTree(definition);
            JsonNode submissionRoot = parseSubmission(submission);
            JsonNode components = definitionRoot.get("components");
            if (components == null || !components.isArray()) {
                return List.of();
            }

            List<ChecklistSectionModelDTO> sections = new ArrayList<>();
            List<ChecklistFieldModelDTO> rootFields = new ArrayList<>();

            for (JsonNode component : components) {
                String type = textOrNull(component, "type");
                if (ACCORDION.equals(type)) {
                    sections.addAll(parseAccordionSections(component, submissionRoot));
                } else {
                    rootFields.add(parseField(component, submissionRoot));
                }
            }

            if (!rootFields.isEmpty()) {
                ChecklistSectionModelDTO rootSection = new ChecklistSectionModelDTO();
                rootSection.setFields(rootFields);
                sections.add(0, rootSection);
            }

            return sections;
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private static JsonNode parseSubmission(String submission) {
        if (submission == null || submission.isBlank()) {
            return MAPPER.createObjectNode();
        }
        try {
            return MAPPER.readTree(submission);
        } catch (Exception ignored) {
            return MAPPER.createObjectNode();
        }
    }

    private static List<ChecklistSectionModelDTO> parseAccordionSections(JsonNode accordion, JsonNode submission) {
        List<ChecklistSectionModelDTO> sections = new ArrayList<>();
        sections.add(buildSection(accordion, submission));

        JsonNode children = accordion.get("components");
        if (children == null || !children.isArray()) {
            return sections;
        }

        for (JsonNode child : children) {
            if (ACCORDION.equals(textOrNull(child, "type"))) {
                sections.addAll(parseAccordionSections(child, submission));
            }
        }
        return sections;
    }

    private static ChecklistSectionModelDTO buildSection(JsonNode accordion, JsonNode submission) {
        ChecklistSectionModelDTO section = new ChecklistSectionModelDTO();
        section.setSectionName(textOrNull(accordion, "label"));

        List<ChecklistFieldModelDTO> fields = new ArrayList<>();
        JsonNode children = accordion.get("components");
        if (children != null && children.isArray()) {
            for (JsonNode child : children) {
                if (!ACCORDION.equals(textOrNull(child, "type"))) {
                    fields.add(parseField(child, submission));
                }
            }
        }
        section.setFields(fields);
        return section;
    }

    private static ChecklistFieldModelDTO parseField(JsonNode component, JsonNode submission) {
        ChecklistFieldModelDTO field = new ChecklistFieldModelDTO();
        field.setLabel(textOrNull(component, "label"));
        field.setFieldType(textOrNull(component, "type"));

        String key = textOrNull(component, "key");
        if (key == null || !submission.has(key) || submission.get(key).isNull()) {
            return field;
        }

        JsonNode valueNode = submission.get(key);
        String type = field.getFieldType();

        if (CHECKLIST_ITEM.equals(type)) {
            field.setValue(formatChecklistResponse(textOrNull(valueNode, "response")));
            field.setComment(textOrNull(valueNode, "comment"));
        } else if (UPLOAD_FILE.equals(type)) {
            field.setDocumentNames(extractDocumentNames(valueNode));
        } else if (MULTI_TEXT.equals(type) && valueNode.isArray()) {
            field.setValue(joinArrayValues(valueNode));
        } else if (valueNode.isTextual()) {
            field.setValue(stripHtml(valueNode.asText()));
        } else if (valueNode.isNumber() || valueNode.isBoolean()) {
            field.setValue(valueNode.asText());
        } else if (valueNode.isArray()) {
            field.setValue(joinArrayValues(valueNode));
        } else if (valueNode.isObject()) {
            field.setValue(formatObjectValue(valueNode));
        }

        return field;
    }

    private static List<String> extractDocumentNames(JsonNode valueNode) {
        if (valueNode == null || !valueNode.isArray()) {
            return List.of();
        }
        List<String> names = new ArrayList<>();
        for (JsonNode documentNode : valueNode) {
            String name = textOrNull(documentNode, "name");
            if (name == null) {
                name = textOrNull(documentNode, "documentName");
            }
            if (name != null && !name.isBlank()) {
                names.add(name);
            }
        }
        return names;
    }

    private static String joinArrayValues(JsonNode arrayNode) {
        List<String> values = new ArrayList<>();
        for (JsonNode item : arrayNode) {
            if (item.isNull()) {
                continue;
            }
            if (item.isTextual()) {
                values.add(stripHtml(item.asText()));
            } else if (item.isNumber() || item.isBoolean()) {
                values.add(item.asText());
            }
        }
        return values.isEmpty() ? null : String.join(", ", values);
    }

    private static String formatObjectValue(JsonNode objectNode) {
        String name = textOrNull(objectNode, "name");
        if (name != null && !name.isBlank()) {
            return name;
        }
        String response = textOrNull(objectNode, "response");
        if (response != null) {
            return formatChecklistResponse(response);
        }
        String comment = textOrNull(objectNode, "comment");
        if (comment != null && !comment.isBlank()) {
            return comment;
        }
        return null;
    }

    private static String formatChecklistResponse(String response) {
        if (response == null || response.isBlank() || "null".equalsIgnoreCase(response)) {
            return null;
        }
        return switch (response) {
            case "YES" -> "Yes";
            case "NO" -> "No";
            case "ONGOING" -> "Ongoing";
            case "N_A" -> "N/A";
            default -> response;
        };
    }

    private static String stripHtml(String value) {
        if (value == null) {
            return null;
        }
        return value.replaceAll("<[^>]+>", "").trim();
    }

    private static String textOrNull(JsonNode node, String fieldName) {
        if (node == null || !node.has(fieldName) || node.get(fieldName).isNull()) {
            return null;
        }
        JsonNode value = node.get(fieldName);
        return value.isTextual() ? value.asText() : value.toString();
    }
}
