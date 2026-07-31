package com.africinvest.migration.partitions.bloc120;

import com.africinvest.migration.SpringUtility;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.jdbc.core.JdbcTemplate;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

public class V1_543_0__syncAllDocumentsMetadataFromSingularValues extends BaseJavaMigration {

    private final JdbcTemplate jdbcTemplate = SpringUtility.getBean(JdbcTemplate.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public void migrate(Context context) {
        List<String> singularValues = jdbcTemplate.queryForList(
                "SELECT value FROM singular_value " +
                        "WHERE value IS NOT NULL " +
                        "AND value LIKE '%\"id\"%' " +
                        "AND (value LIKE '%\"description\"%' " +
                        "OR value LIKE '%\"summary\"%' " +
                        "OR value LIKE '%\"year\"%' " +
                        "OR value LIKE '%\"categories\"%' " +
                        "OR value LIKE '%\"relatedTo\"%')",
                String.class
        );

        List<JsonNode> documentNodes = new ArrayList<>();
        for (String singularValue : singularValues) {
            collectDocumentNodes(singularValue, documentNodes);
        }

        if (documentNodes.isEmpty()) {
            System.out.println("[V1_541_0] No document metadata found in singular_value. Migration skipped.");
            return;
        }

        for (JsonNode documentNode : documentNodes) {
            syncDocumentMetadata(documentNode);
        }

        System.out.println("[V1_541_0] Document metadata synchronized from singular_value.");
    }

    private void collectDocumentNodes(String jsonValue, List<JsonNode> documentNodes) {
        try {
            JsonNode root = objectMapper.readTree(jsonValue);
            if (!root.isArray()) {
                return;
            }
            for (JsonNode node : root) {
                if (isDocumentNode(node)) {
                    documentNodes.add(node);
                }
            }
        } catch (Exception ignored) {
            // Not a valid document JSON array — skip safely.
        }
    }

    private void syncDocumentMetadata(JsonNode node) {
        Long documentId = node.get("id").asLong();
        syncDescription(documentId, node);
        syncSummary(documentId, node);
        syncYear(documentId, node);
        syncCategories(documentId, node);
        syncRelatedTo(documentId, node);
    }

    private void syncDescription(Long documentId, JsonNode node) {
        if (!hasText(node, "description")) return;

        jdbcTemplate.update(
                "UPDATE document SET description = ? WHERE id = ? AND (description IS NULL OR TRIM(description) = '')",
                node.get("description").asText(),
                documentId
        );
    }

    private void syncSummary(Long documentId, JsonNode node) {
        if (!hasText(node, "summary")) return;

        jdbcTemplate.update(
                "UPDATE document SET summary = ? WHERE id = ? AND (summary IS NULL OR TRIM(summary) = '')",
                node.get("summary").asText(),
                documentId
        );
    }

    private void syncYear(Long documentId, JsonNode node) {
        if (!node.hasNonNull("year")) return;

        jdbcTemplate.update(
                "UPDATE document SET year = ? WHERE id = ? AND year IS NULL",
                node.get("year").asInt(),
                documentId
        );
    }

    private void syncCategories(Long documentId, JsonNode node) {
        if (!node.has("categories") || !node.get("categories").isArray()) return;

        for (JsonNode categoryNode : node.get("categories")) {
            if (!categoryNode.hasNonNull("id")) continue;

            Long categoryId = categoryNode.get("id").asLong();
            jdbcTemplate.update(
                    "INSERT IGNORE INTO document__categories (document_id, categories_id) " +
                            "SELECT ?, ? FROM DUAL " +
                            "WHERE EXISTS (SELECT 1 FROM document WHERE id = ?) " +
                            "AND EXISTS (SELECT 1 FROM edm_category WHERE id = ?)",
                    documentId, categoryId, documentId, categoryId
            );
        }
    }

    private void syncRelatedTo(Long documentId, JsonNode node) {
        if (!node.has("relatedTo") || !node.get("relatedTo").isArray()) return;

        for (JsonNode relatedToNode : node.get("relatedTo")) {
            if (!relatedToNode.hasNonNull("id")) continue;

            Long relatedToId = relatedToNode.get("id").asLong();
            jdbcTemplate.update(
                    "INSERT IGNORE INTO document__related_to (document_id, relatedTo_id) " +
                            "SELECT ?, ? FROM DUAL " +
                            "WHERE EXISTS (SELECT 1 FROM document WHERE id = ?) " +
                            "AND EXISTS (SELECT 1 FROM africinvest_entity_summary WHERE id = ?)",
                    documentId, relatedToId, documentId, relatedToId
            );
        }
    }

    private boolean isDocumentNode(JsonNode node) {
        return node != null
                && node.hasNonNull("id")
                && (hasText(node, "description")
                || hasText(node, "summary")
                || node.hasNonNull("year")
                || hasNonEmptyArray(node, "categories")
                || hasNonEmptyArray(node, "relatedTo"));
    }

    private boolean hasText(JsonNode node, String fieldName) {
        return node.hasNonNull(fieldName) && !node.get(fieldName).asText().trim().isEmpty();
    }

    private boolean hasNonEmptyArray(JsonNode node, String fieldName) {
        return node.has(fieldName) && node.get(fieldName).isArray() && node.get(fieldName).size() > 0;
    }
}