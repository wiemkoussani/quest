package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.SPV;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SPVRepository extends CrudRepository<SPV, Long>, SPVRepositoryCustom,
    JpaSpecificationExecutor<SPV>, RevisionRepository<SPV, Long, Integer> {

  public long count();

  public Page<SPV> findAll(Pageable pageable);

  public List<SPV> findByOrderByCreationDateDesc();

  @Query("select distinct spv from SPV as spv where spv.shortName LIKE %?1% ")
  public List<SPV> findByWordSearch(String word);

  @Query("select distinct spv.shortName from SPV as spv")
  List<String> findAllShortNames();

  List<SPV> findByShortName(String shortname);

  public List<SPV> findByInternalManagersContains(AfricinvestEntity user);

  Long countByShortName(String shortName);

  Long countByLegalName(String legalName);

  @Query("select distinct spv from SPV as spv where ?1 IN ( select director.id FROM spv.directors director)")
  public List<SPV> findByDirectorId(Long id);

  @Query("select distinct spv from SPV as spv where ?1 IN (select authorizedSignatory.id FROM spv.authorizedSignatories authorizedSignatory)")
  public List<SPV> findByAuthorizedSignatoryId(Long id);

  @Query("select distinct spv from SPV as spv where ?1 IN (select shareholding.shareholderDetails.id FROM spv.shareholders shareholding)")
  public List<SPV> findByShareholdingId(Long id);

}
