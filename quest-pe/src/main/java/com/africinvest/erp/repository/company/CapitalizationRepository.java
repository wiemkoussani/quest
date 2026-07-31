package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.Capitalization;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;


public interface CapitalizationRepository extends JpaRepository<Capitalization, Long>,
        GenericDeleteRepository<Capitalization, Long>, RevisionRepository<Capitalization, Long, Integer> {

  public void deleteByCompany_Id(Long companyId);

  @Query("select c from Capitalization c inner join fetch c.documents documents where documents.id = ?1")
  List<Capitalization> findCapitalizationsByDocumentsId(Long documentId);
}
