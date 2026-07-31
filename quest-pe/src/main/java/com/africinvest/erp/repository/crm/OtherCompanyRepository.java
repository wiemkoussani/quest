package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.OtherCompany;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface OtherCompanyRepository
    extends CrudRepository<OtherCompany, Long>, OtherCompanyRepositoryCustom,
    JpaSpecificationExecutor<OtherCompany>, RevisionRepository<OtherCompany, Long, Integer> {

  @Query("select distinct otherCompany from OtherCompany as otherCompany where name LIKE %?1%")
  public List<OtherCompany> findByWordSearch(String word);

  @Query("select distinct otherCompany from OtherCompany as otherCompany where name LIKE %?1%")
  public List<OtherCompany> findParcialByWordSearch(String word, Pageable pageable);

  @Query("select distinct otherCompany.id from OtherCompany as otherCompany where name = ?1")
  public List<Long> findOtherCompanies(String relatedTo);

  public Page<OtherCompany> findByActiveTrue(Pageable pageable);

  public long count(Specification sp);

  public Page<OtherCompany> findAll(Specification sp, Pageable pageable);

  public List<OtherCompany> findAll();

  public List<OtherCompany> findByActiveTrue();

  Long countByName(String name);

}
