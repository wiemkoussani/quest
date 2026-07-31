package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.company.CoInvestor;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.CompanyFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyGridDto;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CompanyRepositoryCustom {

  ResultListWrapper<CompanyGridDto> findFilteredPage(CompanyFilterDto filter, Pageable pageRequest);


  ResultListWrapper<Company> findCompanyByProfile(List<Long> locations,
      List<Long> officesInCharge,
      List<Long> sectors,
      List<Long> primarySectors,
      List<Long> secondarySectors,
      List<Long> excludedCompanies,
      List<Long> funds);

  public ResultListWrapper<Company> findCompanyByComparatorFilter(List<Long> companies,
      List<Long> sectors,
      List<Long> funds, List<Long> locations);

  public ResultListWrapper<Company> findGlobalSearchCompanyByName(String word, AIUser currentUser);

  Page getRemovedCompanies(int page, int itemPerPage);

  List<Action> getDeletedActions(Long entityId, Integer revisionNumber);

  List<CoInvestor> getRemovedCoInvestors(Long companyId, Integer revisionNumber);

  Company findCompanyAtSpecificRevision(Long companyId, Integer revisionId);

  List<Action> findCompanyActionsAtSpecificRevision(Long companyId, Integer revisionId);

  List<CapTable> findCompanyCaptableInfosAtSpecificRevision(Long capitalizationId,
      Integer revisionId);

  List<Meeting> findCompanyMeetingsByCategoryAtSpecificRevision(Long entityId,
      Long meetingCategoryId, Integer revisionId);

  List<ShareholdingEvent> findAllEventsByCompanyAndCaptableNameAtSpecificRevision(
      Integer revisionId, Long capTableId, String name);

}
