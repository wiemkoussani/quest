package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Action;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.history.RevisionRepository;

public interface ActionRepository extends GenericDeleteRepository<Action, Long>,
    RevisionRepository<Action, Long, Integer> {

  List<Action> findByCompanyId(Long id);

  void deleteByCompany_Id(Long companyId);

  @Modifying
  @NativeQuery("delete from ACTION_OWNERS where OWNER_ID = ?1")
  public void deleteOwner(Long userId);
}
