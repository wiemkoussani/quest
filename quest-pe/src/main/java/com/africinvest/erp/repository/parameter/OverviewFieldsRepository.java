package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface OverviewFieldsRepository extends CrudRepository<OverviewFields, Long>,
    RevisionRepository<OverviewFields, Long, Integer>, OverviewFieldsRepositoryCustom {

  public OverviewFields findByLabel(String label);

  @Query("select o from OverviewFields o where o.label = ?1 and o.mandatoryFieldsEnum in ?2")
  public List<OverviewFields> findByLabelAndMandatoryFieldsEnumIn(String label, List<MandatoryFieldsEnum> mandatoryFields);


  @Query("select o from OverviewFields o where o.label = ?1 and o.mandatoryFieldsEnum = ?2 order by o.id asc")
  List<OverviewFields> findByLabelAndMandatoryFieldsEnum(String label, MandatoryFieldsEnum mandatoryFieldsEnum);

  public OverviewFields findFirstByLabel(String label);

  List<OverviewFields> findAllByRelatedEntityEnum(OverviewFieldRelatedEntityEnum relatedEntityEnum);

  List<OverviewFields> findAllByMandatoryFieldsEnum(MandatoryFieldsEnum mandatoryFieldsEnum);

  List<OverviewFields> findAll();


  @Modifying
  @Query("Update  OverviewFields p  set p.label= ?1 where p.id = ?2")
  public void updateOverviewFields(String label, Long id);

  @Query("select overviewField from OverviewFields as overviewField where overviewField.label in ?1")
  public List<OverviewFields> findOverviewFieldsByValues(Set<String> values);

  public List<OverviewFields> findOverviewFieldsByMandatoryFieldsEnum(
      MandatoryFieldsEnum mandatoryFieldsEnum);

  List<OverviewFields> findOverviewFieldsByLabelAndMandatoryFieldsEnum(String label, MandatoryFieldsEnum mandatoryFieldsEnum);

  void deleteByLabel(String label);

  List<OverviewFields> findByLabelKeyIn(List<String> labelKeys);

  List<OverviewFields> findAllByRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum relatedFieldSet);

  int countOverviewFieldsByLabelAndMandatoryFieldsEnum(String label, MandatoryFieldsEnum mandatoryFieldsEnum);

  int countOverviewFieldsByMandatoryFieldsEnum(MandatoryFieldsEnum mandatoryFieldsEnum);

  @Query("SELECT ov FROM OverviewFields  AS ov  WHERE ov.label IN :labels AND ov.mandatoryFieldsEnum IS NOT NULL")
  List<OverviewFields> findAllByLabelInAndHasMandatory(List<String> labels);

  @Query("SELECT ov FROM OverviewFields  AS ov  WHERE ov.label IN :labels AND ov.mandatoryFieldsEnum IS NULL")
  List<OverviewFields> findAllByLabelInAndNoMandatory(List<String> labels);

  @Modifying
  @Query("DELETE FROM OverviewFields e WHERE e.id IN :ids")
  void deleteIfExists(@Param("ids") List<Long> ids);

  @Query(value = "select e.id FROM OverviewFields e WHERE  e.relatedFieldSetEnum = ?1 AND e.mandatoryFieldsEnum = ?2 and e not in (SELECT c.field FROM ConfigurableOverviewFields c )")
  List<Long> findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum,
      MandatoryFieldsEnum mandatoryFieldsEnum);

}
