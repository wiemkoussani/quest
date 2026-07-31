package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.CashflowFields;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CashflowFieldsRepository extends CrudRepository<CashflowFields, Long>,
    RevisionRepository<CashflowFields, Long, Integer>, CashflowFieldsRepositoryCustom {

  List<CashflowFields> findAll();

  List<CashflowFields> findByLabel(String label);

  Optional<CashflowFields> findByLabelAndActiveTrue(String label);

  Optional<CashflowFields> findByLabelKeyAndActiveTrue(String labelKey);

  CashflowFields findByLabelAndLabelKey(String label, String labelKey);

  CashflowFields findByLabelKey(String labelKey);

  @Query(value = "select label from CashflowFields ")
  List<String> findAllCashflowFieldLabels();

  List<CashflowFields> findByLabelIsIn(Collection<String> labels);

    List<CashflowFields> findByLabelKeyIsInAndActiveTrue(Collection<String> labelKeys);

    List<CashflowFields> findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc();
  List<CashflowFields> findByActiveTrueOrderBySortRankAsc();


  @Modifying
    @Query("update CashflowFields p set p.active=false where p.id in ?1")
    void deleteCashflowFields(List<Long> ids);
}
