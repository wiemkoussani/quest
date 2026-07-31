package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactInfoRepository extends CrudRepository<ContactInfo, Long>,
        RevisionRepository<ContactInfo, Long, Integer> {

    public List<ContactInfo> findByInfoType(ContactInfoEnum type);

}
