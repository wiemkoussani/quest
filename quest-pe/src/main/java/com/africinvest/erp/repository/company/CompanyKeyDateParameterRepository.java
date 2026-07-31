package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CompanyKeyDateParameterRepository extends
    CrudRepository<CompanyKeyDateParameter, Long>,
    RevisionRepository<CompanyKeyDateParameter, Long, Integer> {

  List<CompanyKeyDateParameter> findByActiveTrueOrderBySortRankAsc();

  @Modifying
  @Query("update CompanyKeyDateParameter p set p.value=concat(p.value,p.id),p.active=false where p.id in ?1")
  void setActiveFalseAndUpdateValue(List<Long> ids);

  CompanyKeyDateParameter findByActiveTrueAndValue(String value);

  List<CompanyKeyDateParameter> findByActiveFalse();

  @NativeQuery("select * from CompanyKeyDateParameter where active = true")
  List<CompanyKeyDateParameter> findCompanyKeyDateParameterByActive();

  Set<CompanyKeyDateParameter> findByValueInAndActiveTrue(Set<String> companyKeyDateFields);
}
