package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.beans.EntityDeleteJointsConfigInitiBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.configuration.ConflictedJointEntityDetailsDto;
import com.africinvest.erp.dto.configuration.ConflictedJointEntityDto;
import com.africinvest.erp.repository.commons.EntityJointsValidation;
import com.africinvest.utils.ConflictedJointEntityDetailsDtoUtils;
import com.africinvest.utils.EntityDeleteJointsCheckConfiguration;
import com.africinvest.utils.EntityJointConfiguration;
import com.africinvest.utils.EntityJointsValidationResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.formula.functions.T;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EntityJointsValidationImpl implements EntityJointsValidation<T> {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final EntityDeleteJointsConfigInitiBean deleteJointsConfigInitBean;
  private final EntityDeleteJointsCheckConfiguration entityDeleteJointsCheckConfiguration;
  @PersistenceContext
  private EntityManager entityManager;

    private void proceedResults(EntityJointConfiguration e,
                                Map<String, ConflictedJointEntityDto> conflictedJointEntityDetailsByCategory, ConflictedJointEntityDto conflictedJointEntity,
                                Query sqlQuery) {
        if (!conflictedJointEntityDetailsByCategory.containsKey(e.getEntityName())) {
            conflictedJointEntityDetailsByCategory.put(e.getEntityName(),
                    conflictedJointEntity);
        }
        sqlQuery.getResultList().forEach(result -> {
            try {
                Method convertResult = ConflictedJointEntityDetailsDtoUtils.class
                        .getMethod("getConvertedResult", Object.class, String.class);
                ConflictedJointEntityDetailsDto conflictedJointEntityDetails = (ConflictedJointEntityDetailsDto) convertResult
                        .invoke(entityDeleteJointsCheckConfiguration, result, e.getEntityName());
                if (conflictedJointEntityDetails == null) {
                    return;
                }
                if (!e.getEntityName().equals("Task") && e.getDescription() != null) {
                    conflictedJointEntityDetails.setName(
                            conflictedJointEntityDetails.getName() + " (" + e.getDescription() + ")");
                }
                boolean contains = conflictedJointEntityDetailsByCategory.get(e.getEntityName())
                        .getRelatedEntities()
                        .stream()
                        .anyMatch(x -> (Objects.equals(x.getId(), conflictedJointEntityDetails.getId())
                                && Objects.equals(x.getType(), conflictedJointEntityDetails.getType())));
                if (!contains) {
                    conflictedJointEntityDetailsByCategory.get(e.getEntityName())
                            .getRelatedEntities()
                            .add(conflictedJointEntityDetails);
                }
            } catch (NoSuchMethodException | IllegalAccessException |
                     InvocationTargetException ex) {
                System.out.println("class name not found");
                logger.error("An error occurred", ex);
            }
        });
    }

    @Override
    public EntityJointsValidationResult checkEntityJoints(Class<T> entity, Long entityId) {
        List<EntityJointConfiguration> jointsConfig = new ArrayList<>(deleteJointsConfigInitBean.getJointsConfigurationByClass()
            .get(entity));
        if (AIUser.class.isAssignableFrom(entity)) {
            entityDeleteJointsCheckConfiguration.addUserOwnershipCriteriaDependencies(jointsConfig, entityId);
        }

        Map<String, ConflictedJointEntityDto> conflictedJointEntityDetailsByCategory = new HashMap<>();
        List<ConflictedJointEntityDto> conflictedJointEntites = new ArrayList<>();
        jointsConfig
            .forEach(e -> {
                ConflictedJointEntityDto conflictedJointEntity = new ConflictedJointEntityDto();
                conflictedJointEntity.setCategory(e.getEntityName());
                e.getQuery().forEach(q -> {
                    try {
                        Class<?> entityClass = Class.forName(e.getEntityFullName());
                        String cleanQuery = q.trim();
                        if (cleanQuery.endsWith(";")) {
                            cleanQuery = cleanQuery.substring(0, cleanQuery.length() - 1);
                        }

                        String idQuerySql = "SELECT DISTINCT native_result.id FROM (" + cleanQuery + ") native_result";

                        Query idQuery = entityManager.createNativeQuery(idQuerySql);
                        idQuery.setParameter("entityID", entityId);

                        List<Long> ids = ((List<?>) idQuery.getResultList()).stream()
                            .filter(Objects::nonNull)
                            .map(value -> value instanceof Number
                                ? ((Number) value).longValue()
                                : Long.parseLong(value.toString().trim()))
                            .distinct()
                            .toList();
                        if (!ids.isEmpty()) {
                            Query entityQuery = entityManager.createQuery(
                                "SELECT e FROM " + entityClass.getSimpleName() + " e WHERE e.id IN :ids", entityClass);
                            entityQuery.setParameter("ids", ids);
                            proceedResults(e, conflictedJointEntityDetailsByCategory, conflictedJointEntity, entityQuery);
                        }
                    } catch (ClassNotFoundException ex) {
                        logger.error("An error occurred", ex);
                    }
                });
                e.getCriteriaQueries().forEach(q -> {
                    Query sqlQuery = entityManager.createQuery(q);
                    if (!sqlQuery.getResultList().isEmpty()) {
                        proceedResults(e, conflictedJointEntityDetailsByCategory, conflictedJointEntity, sqlQuery);
                    }
                });
            });
        EntityJointsValidationResult entityJointsValidation = new EntityJointsValidationResult();
        conflictedJointEntityDetailsByCategory.values().removeIf(dto -> dto.getRelatedEntities().isEmpty());
        entityJointsValidation.setDeletable(conflictedJointEntityDetailsByCategory.values().isEmpty());
        conflictedJointEntites.addAll(conflictedJointEntityDetailsByCategory.values());
        entityJointsValidation.setConflictedJointsEntites(conflictedJointEntites);
        return entityJointsValidation;
    }

}
