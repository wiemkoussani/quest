package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.Affiliate;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.history.RevisionRepository;

public interface AffiliateRepository extends GenericDeleteRepository<Affiliate, Long>,
    RevisionRepository<Affiliate, Long, Integer> {

  public void deleteByCompany_Id(Long companyId);

  @Modifying
  @NativeQuery("delete from AFFILIATES_BOARD_REPRESENTATIVES where REPRESENTATIVE_ID = ?1")
  public void deleteUserRepresentative(Long userId);
}
