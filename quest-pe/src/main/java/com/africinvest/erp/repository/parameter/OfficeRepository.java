package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.Office;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface OfficeRepository extends CrudRepository<Office, Long>,
    RevisionRepository<Office, Long, Integer> {

  @Modifying
  @Query("update Office p set p.active=false where p.id in ?1")
  void deleteOffices(List<Long> ids);

  // public List<Office> findByActiveTrueOrderByOfficeNameAsc();

  public List<Office> findByActiveTrueOrderBySortRankAsc();

  public List<Office> findByOfficeNameAndActiveTrue(String officeName);

  @Query("select office.officeName from Office as office where office.active=true")
  public List<String> findAllActiveOfficeNames();

  @Query("select distinct office from  Office as office where officeName LIKE %?1%  and active=true")
  public List<Office> findByOfficeNameLikeAndActiveTrue(String word);
}
