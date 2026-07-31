package com.africinvest.erp.service.impl.accessRights;

import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AccessRightsUtils implements IAccessRightsUtils {

  private final ContactRepository contactRepository;
  private final CompanyRepository companyRepository;
  private final InvestorRepository investorRepository;
  private final DealRepository dealRepository;
  private final FundRepository fundRepository;
  private final ActivityRepository activityRepository;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  private final InvestorVehicleRepository investorVehicleRepository;

  @Override
  public List<Long> getOwnerIds(AccessRightsModuleEnum module, Long entityId) {

    OwnedEntity ownedEntity = switch (module) {
      case CONTACT -> contactRepository.findById(entityId).orElse(null);
      case COMPANY -> companyRepository.findById(entityId).orElse(null);
      case PIPELINE -> dealRepository.findById(entityId).orElse(null);
      case INVESTOR -> investorRepository.findById(entityId).orElse(null);
      case FUND -> fundRepository.findById(entityId).orElse(null);
      case COMMITTEE -> committeeMeetingRepository.findById(entityId).orElse(null);
      case ACTIVITY -> activityRepository.findById(entityId).orElse(null);
      case VEHICLE -> investorVehicleRepository.findById(entityId).orElse(null);
    };
    return ownedEntity != null ? ownedEntity.getOwnersSet().stream().map(AfricinvestEntity::getId).collect(Collectors.toList())
        : new ArrayList<>();
  }

  public static Long determinePrivilegeLevel(Privilege privilege, AccessRightsStaticSectionEnum section) {
    if (privilege.getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      return PrivilegeLevelsConstants.FULL_ACCESS;
    } else if (privilege.getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section.toString())) {
      return PrivilegeLevelsConstants.VIEW_ACCESS;
    }
    return PrivilegeLevelsConstants.LIST_ACCESS;
  }

  public static Long determinePrivilegeLevelDynamicSection(Privilege privilege, String section) {
    if (privilege.getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section)) {
      return PrivilegeLevelsConstants.FULL_ACCESS;
    } else if (privilege.getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet())
        .contains(section)) {
      return PrivilegeLevelsConstants.VIEW_ACCESS;
    }
    return PrivilegeLevelsConstants.LIST_ACCESS;
  }


}
