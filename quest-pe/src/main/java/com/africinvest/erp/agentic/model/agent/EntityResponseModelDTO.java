package com.africinvest.erp.agentic.model.agent;

import lombok.Getter;
import lombok.Setter;

/**
 * Generic wrapper for responses related to any entity in the system.
 * <p>
 * Encapsulates the identity information of the entity, feature-specific data,
 * and an optional brief description for disambiguation.
 *
 * @param <E> the type representing the entity's identity information
 * @param <T> the type representing the feature-specific data
 */
@Getter
@Setter
public class EntityResponseModelDTO<E, T> {

    /**
     * Basic identity information of the entity.
     * This should include sufficient data to disambiguate entities
     * with similar names or attributes.
     */
    private E entityDetails;

    /**
     * Feature-specific data associated with the entity.
     * Can represent any type of data relevant to the entity, such as
     * timeline entries, activities, KYC information, or other domain-specific content.
     */
    private T data;

    /**
     * Constructor with identity and data.
     *
     * @param entityDetails the entity identity information
     * @param data the feature-specific data
     */
    public EntityResponseModelDTO(E entityDetails, T data) {
        this.entityDetails = entityDetails;
        this.data = data;
    }


}