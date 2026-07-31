package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.crm.Contact;
import org.springframework.data.repository.CrudRepository;

public interface ImpactRepository extends CrudRepository<Contact, Long>, ImpactRepositoryCustom {

}
