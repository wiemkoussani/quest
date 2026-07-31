package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.Collection;
import java.util.List;

public interface ICApprovalInstrumentTypeRepository extends
    CrudRepository<ICApprovalInstrumentType, Long>,
    RevisionRepository<ICApprovalInstrumentType, Long, Integer> {

  public List<ICApprovalInstrumentType> findByActiveTrueOrderBySortRankAsc();

  @Modifying
  @Query("update ICApprovalInstrumentType p set p.active=false where p.id in ?1")
  public void deleteICApprovalInstrumentType(List<Long> ids);

  public ICApprovalInstrumentType findByValueAndActiveTrue(String value);

  public List<ICApprovalInstrumentType> findByValueInAndActiveTrue(Collection<String> value);

}
