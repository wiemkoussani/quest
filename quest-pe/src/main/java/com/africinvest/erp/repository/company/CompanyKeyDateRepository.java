package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.CompanyKeyDate;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyKeyDateRepository extends GenericDeleteRepository<CompanyKeyDate, Long>,
    RevisionRepository<CompanyKeyDate, Long, Integer> {

  void deleteByCompany_Id(Long companyId);

  List<CompanyKeyDate> findAll();
}
