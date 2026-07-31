package com.africinvest.erp.repository.thirdParty;

import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ThirdPartyConfigurationRepository extends JpaRepository<ThirdPartyConfiguration, Long>,
    JpaSpecificationExecutor<ThirdPartyConfiguration> {

  List<ThirdPartyConfiguration> findByProvider(String provider);

  @Query("select tpc from ThirdPartyConfiguration as tpc where tpc.id=?1")
  ThirdPartyConfiguration findBy_Id(Long id);

  @Query("select CASE WHEN COUNT(tpc) > 0 THEN true ELSE false END from ThirdPartyConfiguration as tpc where tpc.name=?1")
  boolean existsByName(String name);

}
