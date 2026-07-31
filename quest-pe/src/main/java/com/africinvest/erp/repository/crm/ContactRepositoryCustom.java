package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ContactRepositoryCustom {

  public ResultListWrapper<Contact> findContactCustom(String firstName, String lastName,
      List<Parameter> types,
      List<AfricinvestEntity> employedBy, List<Long> relatedTo, List<Long> locations,
      Pageable pageable,
      boolean isPageable);


  public ResultListWrapper<Contact> findGlobalSearchContactByName(String word, AIUser currentUser);

  public Page getRemovedContacts(int page, int itemPerPage);

  Contact findContactAtSpecificRevision(Long contactId, Integer revisionId);

  List<Contact> findEntityContactsAtSpecificRevision(Long entityId, Integer revisionId);

  List<Contact> findEntityKeyContactsAtSpecificRevision(Long entityId, Long companyId, Integer revisionId);

  Long countKeyContactsAtSpecificRevision(Long entityId, Long companyId, Integer revisionId);

  Long countContactsAtSpecificRevision(
      Long parentEntityId, Integer revisionId);
}
