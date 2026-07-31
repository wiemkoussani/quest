package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.DealSource;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.stereotype.Repository;

@Repository
public interface DealSourceRepository extends JpaRepository<DealSource, Long> {

  @NativeQuery("select * "
      + " from deal_source as ds, deal__deal_sources as dds"
      + " where ds.id = dds.dealSources_id and dds.deal_id = ?1")
  Set<DealSource> findByDealId(Long dealId);
}
