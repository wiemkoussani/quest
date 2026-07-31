package com.africinvest.erp.repository.specification;


import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;

import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.africinvest.erp.dto.company.CompanyAgentFilterCriteria;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import lombok.extern.slf4j.Slf4j;
import java.util.ArrayList;
import java.util.List;


/**
 * Builds JPA predicates from CompanyAgentFilterCriteria fields.
 * Each non-null field adds a predicate (all combined with AND).
 */
@Slf4j
public class CompanyAgentFilterSpecification implements FilterSpecification<Company> {


    private final CompanyAgentFilterCriteria filter;


    public CompanyAgentFilterSpecification(CompanyAgentFilterCriteria filter) {
        this.filter = filter;
    }


    @Override
    public Predicate toFilterPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        List<Predicate> predicates = new ArrayList<>();

        log.debug("toFilterPredicate: sectors={}, statuses={}, owners={}", filter.getSectors(), filter.getStatuses(), filter.getOwners());

        if (filter.getName() != null && !filter.getName().isBlank()) {
            predicates.add(fuzzyLike(builder, root.get("name"), filter.getName()));
        }

        if (filter.getShortName() != null && !filter.getShortName().isBlank()) {
            predicates.add(fuzzyLike(builder, root.get("shortName"), filter.getShortName()));
        }

        // Handle multiple sectors (OR logic: if any sector matches)
        if (filter.getSectors() != null && !filter.getSectors().isEmpty()) {
            List<Predicate> sectorPredicates = new ArrayList<>();
            Join<Company, GICS> sectorJoin = root.join("companySector", JoinType.INNER);
            // ↑ Changed from LEFT to INNER: only companies WITH sectors
            
            for (String sector : filter.getSectors()) {
                if (sector != null && !sector.isBlank()) {
                 String normalized = sector.toLowerCase().trim();
                 Expression<String> lower = builder.lower(sectorJoin.get("name"));
                 Predicate pred = builder.or(
                   builder.equal(lower, normalized),
                   builder.like(lower, normalized + "%"),
                   builder.like(lower, "%/" + normalized + "%"),
                   builder.like(lower, "%/ " + normalized + "%"));
                 sectorPredicates.add(pred);
                }
            }
            
            if (!sectorPredicates.isEmpty()) {
                Predicate sectorOrPredicate = builder.or(sectorPredicates.toArray(new Predicate[0]));
                predicates.add(sectorOrPredicate);
                query.distinct(true);
            }
        }


        // Handle multiple statuses (OR logic: if any status matches)
        // Note: These investment lifecycle statuses apply to ANY entity category (DEAL, INVESTOR, OTHER, etc.)
        // They filter by the 'dynamicCompanyStatus' field which is category-agnostic
        if (filter.getStatuses() != null && !filter.getStatuses().isEmpty()) {
            log.debug("Applying status filter: {}", filter.getStatuses());
            List<Predicate> statusPredicates = new ArrayList<>();
            for (String statusStr : filter.getStatuses()) {
                if (statusStr != null && !statusStr.isBlank()) {
                    CompanyDynamicStatusEnum statusEnum = resolveEnum(statusStr, CompanyDynamicStatusEnum.values());
            if (statusEnum != null) {
                        Predicate statusPredicate = builder.equal(root.get("dynamicCompanyStatus"), statusEnum);
                        statusPredicates.add(statusPredicate);
                        log.debug("  Added status predicate: {} (enum: {})", statusStr, statusEnum);
                    }
                }
            }
            if (!statusPredicates.isEmpty()) {
                Predicate orPredicate = builder.or(statusPredicates.toArray(new Predicate[0]));
                predicates.add(orPredicate);
                log.debug("Status filter applied: {} predicates", statusPredicates.size());
            }
        } else {
            log.debug("NO status filter (statuses is null/empty)");
        }

        if (filter.getCountry() != null && !filter.getCountry().isBlank()) {
            Join<Company, Address> addressJoin = root.join("fullAddress", JoinType.INNER);
            // ↑ Changed from LEFT to INNER: only companies WITH address
            Join<Address, Location> countryJoin = addressJoin.join("country", JoinType.INNER);
            // ↑ Changed from LEFT to INNER: only companies WITH country
            Expression<String> countryField = countryJoin.get("name");
            predicates.add(fuzzyLike(builder, countryField, filter.getCountry()));
        }

        // Handle multiple categories (OR logic: if any category matches)
        if (filter.getCategories() != null && !filter.getCategories().isEmpty()) {
            List<Predicate> categoryPredicates = new ArrayList<>();
            for (String catStr : filter.getCategories()) {
                if (catStr != null && !catStr.isBlank()) {
                    AfricinvestEntityCategoryEnum categoryEnum = resolveEnum(catStr, AfricinvestEntityCategoryEnum.values());
            if (categoryEnum != null) {
                        categoryPredicates.add(builder.equal(root.get("category"), categoryEnum));
            }
        }
            }
            if (!categoryPredicates.isEmpty()) {
                predicates.add(builder.or(categoryPredicates.toArray(new Predicate[0])));
            }
        }

        // PHASE 1 handles simple baseline filters only
        // Multi-value list filters (countries, offices, types, linkedEntities, owners) are handled in Phase 2
        // This keeps Phase 1 focused on direct Company fields

        log.debug("toFilterPredicate: Total predicates applied: {}", predicates.size());

        if (predicates.isEmpty()) {
            log.debug("NO PREDICATES - returning all companies");
            return builder.isTrue(builder.literal(true));
        }
        return builder.and(predicates.toArray(new Predicate[0]));
    }

    private Predicate fuzzyLike(CriteriaBuilder builder, Expression<String> field, String value) {
        String normalized = value.toLowerCase().trim();
        Predicate like = builder.like(builder.lower(field), "%" + normalized + "%");
        try {
            Expression<String> soundexField = builder.function("SOUNDEX", String.class, field);
            Expression<String> soundexValue = builder.function("SOUNDEX", String.class, builder.literal(value));
            Predicate soundex = builder.equal(soundexField, soundexValue);
            return builder.or(like, soundex);
        } catch (Exception e) {
            return like;
        }
    }

    private <E extends Enum<E>> E resolveEnum(String raw, E[] values) {
        if (raw == null) return null;
        String cleaned = raw.trim().toUpperCase();
        for (E v : values) {
            if (v.name().equals(cleaned)) return v;
        }
        E best = null;
        int bestDist = Integer.MAX_VALUE;
        for (E v : values) {
            int dist = levenshteinDistance(cleaned, v.name());
            if (dist < bestDist) {
                bestDist = dist;
                best = v;
            }
        }
        int threshold = Math.max(2, cleaned.length() / 4);
        return bestDist <= threshold ? best : null;
    }

    private <E extends Enum<E>> E resolveEnumStrict(String raw, E[] values) {
        if (raw == null) return null;
        String cleaned = raw.trim().toUpperCase();
        for (E v : values) {
            if (v.name().equals(cleaned)) return v;
        }
        return null;
    }

    private int levenshteinDistance(String a, String b) {
        int[] costs = new int[b.length() + 1];
        for (int j = 0; j < costs.length; j++) costs[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            costs[0] = i;
            int last = i - 1;
            for (int j = 1; j <= b.length(); j++) {
                int newVal = Math.min(
                        Math.min(costs[j] + 1, costs[j - 1] + 1),
                        last + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
                last = costs[j];
                costs[j] = newVal;
            }
        }
        return costs[b.length()];
    }
    
}
