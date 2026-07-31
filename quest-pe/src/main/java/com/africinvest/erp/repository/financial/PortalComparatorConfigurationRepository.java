package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.PortalComparatorConfiguration;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PortalComparatorConfigurationRepository extends
    CrudRepository<PortalComparatorConfiguration, Long> {

  @Query("select configuration from PortalComparatorConfiguration as configuration where type = 'Financial' AND investorPortalUser is null")
  public List<PortalComparatorConfiguration> getAllFinancialConfigurations();

  @Query("select configuration from PortalComparatorConfiguration as configuration where type = 'ImpactData' AND investorPortalUser is null")
  public List<PortalComparatorConfiguration> getAllImpactDataConfigurations();

  @Query("select configuration from PortalComparatorConfiguration as configuration where type = 'Financial' AND investorPortalUser =?1")
  public List<PortalComparatorConfiguration> getAllPortalFinancialConfigurations(
      InvestorPortalUser investorPortalUser);

  @Query("select configuration from PortalComparatorConfiguration as configuration where type = 'ImpactData' AND investorPortalUser =?1")
  public List<PortalComparatorConfiguration> getAllPortalImpactDataConfigurations(
      InvestorPortalUser investorPortalUser);

  @Modifying
  @NativeQuery("update portal_comparator_configuration set investorPortalUser_id = null where investorPortalUser_id = ?1")
  public void updateOnInvestorPortalUserDelete(Long id);
}
