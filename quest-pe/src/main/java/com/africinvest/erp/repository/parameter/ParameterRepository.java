package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface ParameterRepository extends CrudRepository<Parameter, Long>,
    RevisionRepository<Parameter, Long, Integer> {

  // @Query("from Parameter p where p.active=true AND p.type=?1 sort")

  // public List<Parameter>
  // findByTypeAndActiveTrueOrderByValueAsc(ParameterTypeEnum type);

  public List<Parameter> findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum type);

  public List<Parameter> findByTypeInAndActiveTrueOrderBySortRankAsc(List<ParameterTypeEnum> type);
  // public List<Parameter> findByTypeAndActiveTrueOrderByValue(ParameterTypeEnum
  // type);

  public List<Parameter> findByTypeOrderBySortRankAsc(ParameterTypeEnum type);


  @Modifying
  @NativeQuery("UPDATE parameter SET active = false WHERE id IN (:ids)")
  void deleteParameters(@Param("ids") List<Long> ids);

  @Query("select p from Parameter as p  where p.type=?1 and p.value=?2")
  Parameter findByTypeAndValue(ParameterTypeEnum type, String value);

  @Query("select p from Parameter as p  where p.type=?1 and p.value=?2 and p.active = true ")
  Parameter findByTypeAndValueAndActiveTrue(ParameterTypeEnum type, String value);

  public List<Parameter> findParameterByValueAndType(String value, ParameterTypeEnum type);

  public List<Parameter> findParameterByValueAndTypeAndActiveTrue(String value,
      ParameterTypeEnum type);

  public List<Parameter> findAllByTypeAndActiveTrue(ParameterTypeEnum type);

  public List<Parameter> findByTypeAndActiveTrue(ParameterTypeEnum type);

  // public Parameter findParameterByValueAndTypeAndActiveTrue(String value,
  // ParameterTypeEnum type);

  @Query("select distinct p.value from Parameter as p where p.type=?1 AND p.active=true")
  public List<String> findParameterValuesByTypeAndActiveTrue(ParameterTypeEnum type);

  Optional<List<Parameter>> findAllByValue(String value);

  @Query("select p from Parameter p where p.value like ?1 and p.type in ?2 and p.active = true")
  public List<Parameter> findByValueLikeAndTypeInAndActiveTrue(String value,
      List<ParameterTypeEnum> types);

  public List<Parameter> findByType(ParameterTypeEnum type);

  Set<Parameter> findByValueInAndActiveTrue(Set<String> mainTermFields);
}
