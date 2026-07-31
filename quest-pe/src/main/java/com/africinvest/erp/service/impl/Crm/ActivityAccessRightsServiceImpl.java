package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.service.Crm.IActivityAccessRightsService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@AllArgsConstructor
public class ActivityAccessRightsServiceImpl implements IActivityAccessRightsService {


  private final ActivityRepository activityRepository;

  private final ContactRepository contactRepository;

  private final InvestorRepository investorRepository;

  private final InvestorVehicleRepository investorVehicleRepository;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final CompanyRepository companyRepository;

  private final FundRepository fundRepository;


  @Override
  public Long getActivityPermissionLevel(Long id) {
    Activity activity = activityRepository.findById(id).orElse(null);
    if (activity != null) {
      Long internalPermissionLevel = getActivityInternalPermissionLevel(activity);
      Long externalOrRelatedToPermissionLevel = getActivityExternalOrRelatedToPermissionLevel(activity);
      return Math.min(internalPermissionLevel, externalOrRelatedToPermissionLevel);
    }
    return PrivilegeLevelsConstants.NO_ACCESS;
  }

  public Long getActivityInternalPermissionLevel(Activity activity) {
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.add(activity);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getPrivilegeLevelMap(ownedEntities, AccessRightsModuleEnum.ACTIVITY);
    Long permissionLevel = privilegeMap.getOrDefault(activity.getId(), PrivilegeLevelsConstants.NO_ACCESS);
    return permissionLevel;
  }

  public Long getActivityExternalOrRelatedToPermissionLevel(Activity activity) {
    if (activity.getExtParticipants().isEmpty()) {
      if (activity.getRelatedTo().isEmpty()) {
        return PrivilegeLevelsConstants.FULL_ACCESS;
      } else {
        Boolean notRelatedToContactOrCompanyOrInvestorOrFund = isNotRelatedToContactOrCompanyOrInvestorOrFund(activity.getRelatedTo());
        if (notRelatedToContactOrCompanyOrInvestorOrFund) {
          return PrivilegeLevelsConstants.FULL_ACCESS;
        }
      }
    }
    Long externalPermissionLevel = getExternalPermissionLevel(activity);
    Long relatedToPermissionLevel = getRelatedToPermissionLevel(activity);
    Long permissionLevel = Math.max(externalPermissionLevel, relatedToPermissionLevel);
    return permissionLevel == PrivilegeLevelsConstants.EDIT_ACCESS ? PrivilegeLevelsConstants.FULL_ACCESS : permissionLevel;
  }

  public Boolean isNotRelatedToContactOrCompanyOrInvestorOrFund(Set<AfricinvestEntitySummary> relatedTO) {
    Boolean notRelatedToContactOrCompanyOrInvestorOrFund = true;
    for (AfricinvestEntitySummary summary : relatedTO) {
      if (summary.getType() == AfricinvestEntityEnumType.CONTACT || summary.getType() == AfricinvestEntityEnumType.COMPANY
          || summary.getType() == AfricinvestEntityEnumType.INVESTOR || summary.getType() == AfricinvestEntityEnumType.FUND) {
        notRelatedToContactOrCompanyOrInvestorOrFund = false;
      }
    }
    return notRelatedToContactOrCompanyOrInvestorOrFund;
  }

  private Long getExternalPermissionLevel(Activity activity) {
    Long permissionLevel = PrivilegeLevelsConstants.NO_ACCESS;
    List<Contact> contactList = activity.getExtParticipants();
    Set<OwnedEntity> contactOwnedEntities = new HashSet<>();
    contactOwnedEntities.addAll(contactList);
    Map<Long, Long> contactPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(contactOwnedEntities,
        AccessRightsStaticSectionEnum.CONTACT_ACTIVITIES);
    for (Contact contact : contactList) {
      permissionLevel = Math.max(contactPrivilegeMap.getOrDefault(contact.getId(), PrivilegeLevelsConstants.NO_ACCESS), permissionLevel);
    }
    List<Investor> investors = investorRepository.findByInvestorEntityIdIn(contactList.stream().map(AfricinvestEntity::getId).collect(
        Collectors.toSet()));
    Set<OwnedEntity> investorOwnedEntities = new HashSet<>();
    investorOwnedEntities.addAll(investors);
    Map<Long, Long> investorPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(investorOwnedEntities,
        AccessRightsStaticSectionEnum.INVESTOR_ACTIVITIES);

    for (Investor investor : investors) {
      permissionLevel = Math.max(investorPrivilegeMap.getOrDefault(investor.getId(), PrivilegeLevelsConstants.NO_ACCESS), permissionLevel);
    }
    return permissionLevel;
  }

  private Long getRelatedToPermissionLevel(Activity activity) {
    Long permissionLevel = PrivilegeLevelsConstants.NO_ACCESS;
    Set<AfricinvestEntitySummary> relatedTo = activity.getRelatedTo();
    Set<OwnedEntity> investors = new HashSet<>();
    Set<OwnedEntity> contacts = new HashSet<>();
    Set<OwnedEntity> companies = new HashSet<>();
    Set<OwnedEntity> funds = new HashSet<>();
    Set<OwnedEntity> vehicles = new HashSet<>();

    for (AfricinvestEntitySummary summary : relatedTo) {
      if (summary.getType() == AfricinvestEntityEnumType.INVESTOR) {
        if (!summary.getSubType().equals("VEHICLE")) {
          investorRepository.findById(summary.getId()).ifPresent(investor -> {
            investors.add(investor);
            if (investor.getInvestorEntityType() == AfricinvestEntityEnumType.COMPANY) {
              companyRepository.findById(investor.getInvestorEntity().getId()).ifPresent(company -> {
                companies.add(company);
              });
            } else if (investor.getInvestorEntityType() == AfricinvestEntityEnumType.CONTACT) {
              contactRepository.findById(summary.getId()).ifPresent(contact -> {
                contacts.add(contact);
              });
            }
          });
        } else {
          investorVehicleRepository.findById(summary.getId()).ifPresent(vehicle -> {
            vehicles.add(vehicle);
          });
        }
        ;

      } else if (summary.getType() == AfricinvestEntityEnumType.CONTACT) {
        contactRepository.findById(summary.getId()).ifPresent(contact -> {
          contacts.add(contact);
          if (contact.getInvestor() != null) {
            investors.add(contact.getInvestor());
          }
        });
      } else if (summary.getType() == AfricinvestEntityEnumType.COMPANY) {
        companyRepository.findById(summary.getId()).ifPresent(company -> {
          companies.add(company);
          if (company.getInvestor() != null) {
            investors.add(company.getInvestor());
          }
        });

      } else if (summary.getType() == AfricinvestEntityEnumType.FUND) {
        fundRepository.findById(summary.getId()).ifPresent(fund -> {
          funds.add(fund);
        });
      }
    }

    Map<Long, Long> privilegeMap = new HashMap<>();

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(investors,
        AccessRightsStaticSectionEnum.INVESTOR_ACTIVITIES));

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(vehicles,
        AccessRightsStaticSectionEnum.VEHICLE_ACTIVITIES));

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(contacts,
        AccessRightsStaticSectionEnum.CONTACT_ACTIVITIES));

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(companies,
        AccessRightsStaticSectionEnum.COMPANY_PROFILE));

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(funds,
        AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES));

    for (Map.Entry<Long, Long> privilegeEntry : privilegeMap.entrySet()) {
      permissionLevel = Math.max(privilegeEntry.getValue(), permissionLevel);
    }

    return permissionLevel;
  }

}
