package com.africinvest.erp.service.Crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.ContactFilterDto;
import com.africinvest.erp.dto.crm.ContactAgentFilterDTO;
import org.springframework.data.jpa.domain.Specification;

public interface IContactSpecificationProvider {
  Specification<Contact> getContactFromSpecification(
      ContactFilterDto filter, SpecificationConfig specificationConfig, AIUser... user);
  Specification<Contact> getContactSpecificationFromFilter(ContactAgentFilterDTO filter, SpecificationConfig specificationConfig);
}
