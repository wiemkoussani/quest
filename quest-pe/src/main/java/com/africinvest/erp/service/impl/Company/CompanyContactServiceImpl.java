package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.Relation;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.investor.RelationRepository;
import com.africinvest.erp.service.Company.ICompanyContactService;
import com.africinvest.erp.service.Crm.IContactService;
import java.util.ArrayList;
import java.util.List;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyContactServiceImpl implements ICompanyContactService {

  private final CompanyRepository companyRepository;

  private final DealRepository dealRepository;

  private final ContactRepository contactRepository;

  private final RelationRepository relationRepository;

  private final IContactService contactService;

  private final ContactMapper contactMapper;

  @Override
  @Transactional
  public ResultListWrapper<ContactGridDto> getContactsByEntity(Long entityId, int pageNumber,
      int itemPerPage, boolean... throughDeal)
      throws DealNotFoundException, CompanyNotFoundException {
    Company company = extractCompany((throughDeal.length > 0), entityId);
    if (company != null) {
      Page<Contact> contacts = contactRepository.findAllCompanyContacts(company.getId(),
          PageRequest.of(pageNumber - 1, itemPerPage));
      List<ContactGridDto> result = new ArrayList<>();
      for (Contact contact : contacts) {
        ContactGridDto dto = contactMapper.contactToContactGridDto(contact);
        if (contact.getEmployee() instanceof Investor) {
          dto.setType("Investor");
        } else if (contact.getEmployee() instanceof Company) {
          Company companyContact = (Company) contact.getEmployee();
          if (companyContact.getDynamicCompanyStatus() != null) {
            dto.setType(companyContact.getDynamicCompanyStatus().name());
          }
        } else if (contact.getEmployee() instanceof OtherCompany) {
          OtherCompany otherCompany = (OtherCompany) contact.getEmployee();
          if (otherCompany.getType() != null) {
            dto.setType(otherCompany.getType().getValue());
          }
        }
        result.add(dto);
      }
      Long count = contactRepository.countDealCompanyContact(company.getId());
      return new ResultListWrapper<>(count, result);
    } else {
      throw new CompanyNotFoundException();
    }
  }

  private Company extractCompany(boolean fromDeal, Long entityId) throws DealNotFoundException {
    if (fromDeal) {
      Deal deal = dealRepository.findById(entityId).orElse(null);
      if (deal != null) {
        return deal.getCompany();
      } else {
        throw new DealNotFoundException();
      }
    } else {
      return companyRepository.findById(entityId).orElse(null);
    }
  }

  @Override
  public void removeContact(Long companyId, Long contactId) {
    Contact contact = contactRepository.findById(contactId).orElse(null);
    if (contact.getEmployee().getId().equals(companyId)) {
      relationRepository.deleteAll(contact.getRelations());
      contactService.deleteContact(contactId);
    } else {
      for (Relation relation : contact.getRelations()) {
        if (relation.getName().getId().equals(companyId)) {
          relationRepository.deleteById(relation.getId());
        }
      }
    }
  }

}
