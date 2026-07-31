package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.SubIndustry;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface SubIndustryRepository extends CrudRepository<SubIndustry, Long>,
    RevisionRepository<SubIndustry, Long, Integer> {

  @Modifying
  @Query("update SubIndustry p set p.active=false where p.id in ?1")
  void deleteSubIndustries(List<Long> ids);

  List<SubIndustry> findByNameAndActiveTrue(String name);

  List<SubIndustry> findByName(String name);

  @Query("select distinct ind.name from SubIndustry as ind where ind.active=true")
  public List<String> findAllActiveIndustryNames();

  @Query("select distinct ind.name from SubIndustry as ind")
  public List<String> findAllIndustryNames();
}
