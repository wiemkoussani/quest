package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.shareholding.Shareholder;
import com.africinvest.erp.domain.shareholding.Shareholding;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface ShareholderRepository extends GenericDeleteRepository<Shareholder, Long>,
    RevisionRepository<Shareholder, Long, Integer> {

  public void deleteBySpv_Id(Long id);

  @Query("select shareholder from Shareholder as shareholder where shareholder.capTable.capitalization.company = ?1 and shareholder.capTable.name=?2 order by  shareholder.id asc")
  List<Shareholder> findAllShareholdersByCompanyAndCaptableName(Company company, String name);

  @Query("select shareholder from Shareholder as shareholder where shareholder.spv = ?1  order by  shareholder.id asc")
  List<Shareholder> findAllShareholdersBySpv(SPV spv);

  @Query("select shareholder.capTable.capitalization.company from Shareholder as shareholder where shareholder.shareholderDetails.id = ?1")
  List<Company> findByAfricinvestEntitySummaryId(Long id);

  @Query("select sh from Shareholding sh where sh.shareholder.id = ?1")
  List<Shareholding> findShareholdingByShareholderId(Long id);

}
