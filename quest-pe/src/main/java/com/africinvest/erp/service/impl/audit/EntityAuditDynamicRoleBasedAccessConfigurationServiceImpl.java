package com.africinvest.erp.service.impl.audit;

import com.africinvest.erp.converters.mappers.RoleBasedAccessConfigurationMapper;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.service.Audit.IEntityAuditDynamicRoleBasedAccessConfigurationService;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EntityAuditDynamicRoleBasedAccessConfigurationServiceImpl implements IEntityAuditDynamicRoleBasedAccessConfigurationService {

  private final RoleBasedAccessConfigurationMapper roleBasedAccessConfigurationMapper;
  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public DynamicRoleBasedAccessConfigurationDto findEntityRoleBasedAccessConfigurationRevision(
      Long entityId, Integer revisionNumber) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List<DynamicRoleBasedAccessConfiguration> dynamicRoleBasedAccessConfigurations = auditReader.createQuery()
        .forRevisionsOfEntity(DynamicRoleBasedAccessConfiguration.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionNumber))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("relatedTo_id").eq(entityId)))
        .getResultList();
    DynamicRoleBasedAccessConfiguration dynamicRoleBasedAccessConfiguration;
    DynamicRoleBasedAccessConfigurationDto dto = new DynamicRoleBasedAccessConfigurationDto();
    if (dynamicRoleBasedAccessConfigurations != null) {
      dynamicRoleBasedAccessConfiguration = dynamicRoleBasedAccessConfigurations.get(0);
      List<RoleBasedAccessConfiguration> roleBasedAccessConfiguration = auditReader.createQuery()
          .forRevisionsOfEntity(RoleBasedAccessConfiguration.class, true, false)
          .add(AuditEntity.and(AuditEntity.revisionNumber().between(0, revisionNumber),
              AuditEntity.property("relatedConfiguration_id")
                  .eq(dynamicRoleBasedAccessConfiguration.getId()))).getResultList();
      dynamicRoleBasedAccessConfiguration.setRoleBasedAccessConfiguration(
          roleBasedAccessConfiguration);
      dto = roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto(
          dynamicRoleBasedAccessConfiguration);
    }

    return dto;
  }

  @Override
  public DynamicRoleBasedAccessConfigurationDto getDealRoleBasedAccessConfigurationRevision(
      Long entityId, Integer revisionNumber) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List<DynamicRoleBasedAccessConfiguration> dynamicRoleBasedAccessConfigurations = auditReader.createQuery()
        .forRevisionsOfEntity(DynamicRoleBasedAccessConfiguration.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionNumber))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("relatedDeal_id").eq(entityId)))
        .getResultList();
    DynamicRoleBasedAccessConfiguration dynamicRoleBasedAccessConfiguration = new DynamicRoleBasedAccessConfiguration();
    DynamicRoleBasedAccessConfigurationDto dto = new DynamicRoleBasedAccessConfigurationDto();
    if (dynamicRoleBasedAccessConfigurations != null) {
      dynamicRoleBasedAccessConfiguration = dynamicRoleBasedAccessConfigurations.get(0);
      List<RoleBasedAccessConfiguration> roleBasedAccessConfiguration = auditReader.createQuery()
          .forRevisionsOfEntity(RoleBasedAccessConfiguration.class, true, false)
          .add(AuditEntity.and(AuditEntity.revisionNumber().between(0, revisionNumber),
              AuditEntity.property("relatedConfiguration_id")
                  .eq(dynamicRoleBasedAccessConfiguration.getId()))).getResultList();
      dynamicRoleBasedAccessConfiguration.setRoleBasedAccessConfiguration(
          roleBasedAccessConfiguration);
      dto = roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto(
          dynamicRoleBasedAccessConfiguration);
    }

    return dto;
  }
}
