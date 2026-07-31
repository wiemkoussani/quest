package com.africinvest.erp.service.impl.Commons;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.crm.OtherCompanyRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.specification.AfricinvestEntitySummarySpecification;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntitySearsh;
import com.africinvest.erp.service.Crm.IContactSearchService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AfricinvestEntitySearshImpl implements IAfricinvestEntitySearsh {

  private final CompanyRepository companyRepository;

  private final InvestorRepository investorRepository;

  private final OtherCompanyRepository otherCompanyRepository;

  private final ContactRepository contactRepository;

  private final AIUserRepository userRepository;

  private final TagRepository tagRepository;

  private final FundRepository fundRepository;

  private final FundRaisingRepository fundRaisingRepository;

  private final SPVRepository spvRepository;

  private final FundMapper fundMapper;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final AIUserMapper aiUserMapper;

  private final ContactMapper contactMapper;
  private final IContactSearchService contactSearchService;
  private final IAccessRightsSpecificationService accessRightsEntityService;

  @Override
  public List<AfricinvestEntityDto> getCompanies(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Company> companies = companyRepository.findByWordSearch(word);
    for (Company company : companies) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(company));
    }
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getInvestors(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository
        .findByTypeInAndActiveTrue(types);
    for (AfricinvestEntitySummary aeSummary : entities) {
      result.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(aeSummary));
    }
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getOtherCompanies(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<OtherCompany> otherCompanies = otherCompanyRepository.findByWordSearch(word);
    for (OtherCompany otherCompany : otherCompanies) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(otherCompany));
    }
    return result;
  }

  @Override
  @Transactional
  public List<AfricinvestEntityDto> getContacts(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Contact> contacts = contactRepository.findByWordSearch(word);
    for (Contact contact : contacts) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(contact));
    }
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getUsers(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<AIUser> users = userRepository.findByWordSearch(word);
    for (AIUser aiUser : users) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(aiUser));
    }
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getTags(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Tag> tags = tagRepository.findByWordSearch(word);
    for (Tag tag : tags) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(tag));
    }
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getFund(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Fund> funds = fundRepository.findByWordSearch(word);
    for (Fund fund : funds) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fund));
    }
    return result;
  }

  @Override
  public List<AfricinvestEntityDto> getInPortfolioCompanies(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Company> companies = companyRepository.findByWordSearchInPortfolioCompanies(word);
    for (Company company : companies) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(company));
    }
    return result;
  }

  @Override
  public List<FundNameDto> getFundName(String word) {
    List<FundNameDto> result = new ArrayList<>();
    List<Fund> funds = fundRepository.findByWordSearch(word);
    for (Fund fund : funds) {
      result.add(fundMapper.fundToFundNameDto(fund));
    }
    return result;
  }

  @Override
  public List<InvestorDto> getInvestorName(String word) {
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository
        .findByNameLikeAndTypeInAndActiveTrue(word, types);
    return investorRepository.findAllInvestorByIds(entities.stream().map(AfricinvestEntitySummary::getId).toList());
  }


  @Override
  @Transactional
  public List<ContactNameDto> getContactName(String word) {
    List<ContactNameDto> result = new ArrayList<>();
    List<Contact> contacts = contactRepository.findByWordSearch(word);
    for (Contact contact : contacts) {
      result.add(contactMapper.contactToContactNameDto(contact));
    }
    return result;
  }

  @Override
  @Transactional
  public List<AIUserDto> getAIUser(String word) {
    List<AIUserDto> result = new ArrayList<>();
    List<AIUser> users = userRepository.findByWordSearch(word);
    for (AIUser user : users) {
      result.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    return result;
  }

  @Override
  @Transactional
  public List<AfricinvestEntityDto> getFundRaisingName(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<FundRaising> fundRaisings = fundRaisingRepository.findByWordSearch(word);
    for (FundRaising fundRaising : fundRaisings) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fundRaising));
    }
    return result;
  }

  @Override
  @Transactional
  public List<AfricinvestEntityDto> getSPVName(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<SPV> spvList = spvRepository.findByWordSearch(word);
    for (SPV spv : spvList) {
      result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(spv));
    }
    return result;
  }

  public List<AfricinvestEntityDto> getInvestorsContacts(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Contact> contacts = contactSearchService.getContactByWord(
        word);
    List<AfricinvestEntitySummary> investors = africinvestEntitySummaryRepository.findAll(
        findByNameLikeAndTypeInAndCategoryInAndActiveTrueSpecification(word,
            null,
            Arrays.asList(AfricinvestEntityEnumType.INVESTOR)));
    for (Contact contact : contacts) {
      if (contact.getEmployee() != null) {
        AfricinvestEntityDto dto = new AfricinvestEntityDto();
        String employedBy = (contact.getEmployerShortcut() == null) ? "Self Employed"
            : africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(contact.getEmployerShortcut()).getName();
        dto.setId(contact.getId());
        dto.setName(contact.getFirstName() + " " + contact.getLastName() + "(" + employedBy + ")");
        dto.setType(AfricinvestEntityEnumType.CONTACT);
        result.add(dto);
      }
    }

    for (AfricinvestEntitySummary investor : investors) {
      AfricinvestEntityDto dto = new AfricinvestEntityDto();
      dto.setId(investor.getAfricinvestEntity().getId());
      dto.setName(investor.getName());
      dto.setType(AfricinvestEntityEnumType.INVESTOR);
      result.add(dto);
    }
    Collections.sort(result,
        (t1, t2) -> t1.getName().compareToIgnoreCase(t2.getName()) >= 0 ? 1 : -1);
    return result;
  }

  Specification<AfricinvestEntitySummary> findByNameLikeAndTypeInAndCategoryInAndActiveTrueSpecification(String word,
      List<AfricinvestEntityCategoryEnum> categories, List<AfricinvestEntityEnumType> types) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<AfricinvestEntitySummary> entitySpecification = Specification.where(
        new EntitySpecification<>(new AfricinvestEntitySummarySpecification(types, categories, null, word, true), specificationConfig));

    return Specification.where(entitySpecification)
        .and(accessRightsEntityService.getAfricinvestEntitySummarySpecification(types));

  }
}
