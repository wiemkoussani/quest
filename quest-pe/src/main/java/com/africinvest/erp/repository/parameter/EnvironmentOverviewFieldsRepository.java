package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EnvironmentOverviewFieldsRepository extends JpaRepository<EnvironmentOverviewFields, Long> {

  List<EnvironmentOverviewFields> findAllByMandatoryFieldsEnum(MandatoryFieldsEnum mandatoryFieldsEnum);

  List<EnvironmentOverviewFields> findEnvironmentOverviewFieldsByLabelAndMandatoryFieldsEnum(String label,
      MandatoryFieldsEnum mandatoryFieldsEnum);

  @Modifying
  @Query("Update  EnvironmentOverviewFields p  set p.label= ?1 where p.id = ?2")
  public void updateEnvironmentOverviewFields(String label, Long id);

  void deleteByRelatedFieldSetEnumAndMandatoryFieldsEnum(OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum,
      MandatoryFieldsEnum mandatoryFieldsEnum);

  @Query("select o from EnvironmentOverviewFields o where o.label = ?1 and o.mandatoryFieldsEnum = ?2 order by o.id asc")
  public List<EnvironmentOverviewFields> findByLabelAndMandatoryFieldsEnum(String label, MandatoryFieldsEnum mandatoryFields);

  @Query("select environmentOverviewFields from EnvironmentOverviewFields environmentOverviewFields where environmentOverviewFields.label = ?1 and environmentOverviewFields.relatedFieldSetEnum = ?2 and environmentOverviewFields.mandatoryFieldsEnum = ?3 ")
  List<EnvironmentOverviewFields> findByLabelAndMandatoryFieldsEnumAndRelatedFieldSetEnum(String label,
      OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum, MandatoryFieldsEnum mandatoryFieldsEnum);

  @Query("SELECT MAX(e.id) FROM EnvironmentOverviewFields e WHERE e.relatedFieldSetEnum = ?1 AND e.mandatoryFieldsEnum = ?2 " +
      "GROUP BY e.label HAVING COUNT(e.label) > 1")
  List<Long> findDuplicatedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum,
      MandatoryFieldsEnum mandatoryFieldsEnum);

  @Query(value = "select e.id FROM EnvironmentOverviewFields e WHERE  e.relatedFieldSetEnum = ?1 AND e.mandatoryFieldsEnum = ?2 and e not in (SELECT c.environmentOverviewFields FROM ConfigurableOverviewFields c )")
  List<Long> findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum,
      MandatoryFieldsEnum mandatoryFieldsEnum);

  @Modifying
  @Query("DELETE FROM EnvironmentOverviewFields e WHERE e.id != ?1 AND e.label = ?2 AND e.relatedFieldSetEnum = ?3 AND e.mandatoryFieldsEnum = ?4")
  void deleteDuplicateEnvironmentOverviewFields(Long id, String label, OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum,
      MandatoryFieldsEnum mandatoryFieldsEnum);

  @Modifying
  @Query("DELETE FROM EnvironmentOverviewFields e WHERE e.id IN :ids")
  void deleteIfExists(@Param("ids") List<Long> ids);

}
