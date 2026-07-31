package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.CrossFormula;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface CrossFormulaRepository extends CrudRepository<CrossFormula, Long> {

  public Page<CrossFormula> findAll(Specification sp, Pageable pageable);

  public List<CrossFormula> findAll();

  CrossFormula findByIdentifier(String identifier);

  @Query("select cf from CrossFormula cf where id in ?1")
  List<CrossFormula> findAllById(List<Long> ids);

  void deleteByTemplate_Id(Long id);

}
