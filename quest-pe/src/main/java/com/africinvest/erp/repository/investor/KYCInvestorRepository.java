package com.africinvest.erp.repository.investor;

import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.KYCInvestor;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface KYCInvestorRepository extends GenericDeleteRepository<KYCInvestor, Long>,
    RevisionRepository<KYCInvestor, Long, Integer> {

  public void deleteByInvestor(Investor investor);

  public void deleteByInvestorVehicleId(Long investorVehicleId);

  public KYCInvestor findByInvestor(Investor investor);

  @Query("select kyc from KYCInvestor kyc where kyc.investorVehicle.id=?1")
  public KYCInvestor findByInvestorVehicle(Long investorVehicleId);

  @Query("SELECT kyc.submittedForm FROM KYCInvestor kyc WHERE kyc.investor.id IN :investorIds")
  List<SubmittedForm> findSubmittedFormsByInvestorIds(@Param("investorIds") Set<Long> investorIds);

  @Modifying
  @NativeQuery("""
              delete from kyc_investor__documents
              where kyc_investor_id in (:kycInvestorIds)
          """)
  void deleteDocumentsByKycInvestorIds(@Param("kycInvestorIds") Collection<Long> kycInvestorIds);
}
