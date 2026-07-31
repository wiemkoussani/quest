package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.task.DeliverableTaskRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.domain.userManagement.UserProfile;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.repository.company.CompanyRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class DeliverableTasksUtil {

  private final CompanyRepository companyRepository;

  @SuppressWarnings("Duplicates")
  List<Company> fetchCompaniesByProfileAndInclExclLists(
      DeliverableTaskRequest deliverableTaskRequest) {
    List<Company> result = new ArrayList<>();
    List<Long> locationIds = new ArrayList<>();
    List<Long> officeIds = new ArrayList<>();
    List<Long> sectorIds = new ArrayList<>();
    List<Long> primarySectorIds = new ArrayList<>();
    List<Long> secondarySectorIds = new ArrayList<>();
    List<Long> fundsIds = new ArrayList<>();
    List<Long> excludedCompanies = new ArrayList<>();
    for (CompanyProfile profile : deliverableTaskRequest.getSentToCompanies()) {
      if (profile.getOffice() != null) {
        officeIds.add(profile.getOffice().getId());
      }
      for (Location location : profile.getCountries()) {
        locationIds.add(location.getId());
      }
      for (GICS gics : profile.getSectors()) {
        sectorIds.add(gics.getId());
      }
      for (GICS primarySector : profile.getCompanySector()) {
        primarySectorIds.add(primarySector.getId());
      }
      for (GICS secondarySector : profile.getCompanyGroupIndustry()) {
        secondarySectorIds.add(secondarySector.getId());
      }
      for (Fund fund : profile.getFunds()) {
        fundsIds.add(fund.getId());
      }
    }
    if (deliverableTaskRequest.getExcludedCompanies() != null) {
      for (Company excludedCompany : deliverableTaskRequest.getExcludedCompanies()) {
        excludedCompanies.add(excludedCompany.getId());
      }
    }
    if (!locationIds.isEmpty() || !officeIds.isEmpty() || !sectorIds.isEmpty()
        || !excludedCompanies.isEmpty()
        || !fundsIds.isEmpty()) {
      result = (List<Company>) companyRepository
          .findCompanyByProfile(locationIds, officeIds, sectorIds, primarySectorIds, secondarySectorIds, excludedCompanies, fundsIds)
          .getResults();
    }
    result.addAll(deliverableTaskRequest.getIncludedCompanies());
    return result;
  }

  List<AIUser> extractValidatorsByUserProfile(DynamicDealTeam team,
      List<UserProfile> userProfiles) {
    List<AIUser> validators = new ArrayList<>();
    List<String> roleTitles = new ArrayList<>();
    for (UserProfile userProfile : userProfiles) {
      for (TeamMember teamMember : userProfile.getRoles()) {
        roleTitles.add(teamMember.getLabel());
      }
    }
    for (TeamMemberInstance teamMemberInstance : team.getTeamMembers()) {
      if (roleTitles.contains(teamMemberInstance.getTeamMember().getLabel())) {
        validators.add(teamMemberInstance.getConcreteUser());
      }
    }
    return validators;
  }
}
