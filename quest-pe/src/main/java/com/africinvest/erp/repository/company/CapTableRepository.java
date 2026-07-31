package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.company.Company;
import java.util.Optional;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface CapTableRepository extends JpaRepository<CapTable, Long>,
        GenericDeleteRepository<CapTable, Long>, RevisionRepository<CapTable, Long, Integer> {

  @Query("select capTable from CapTable as capTable where capTable.capitalization.company = ?2 and capTable.name=?1 order by  capTable.id asc")
  Optional<CapTable> findByNameAndCompany(String name, Company company);
}
