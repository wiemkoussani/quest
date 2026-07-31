package com.africinvest.erp.service.Crm;

import com.africinvest.erp.agentic.model.contact.*;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.*;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IContactSearchService {

  List<Long> getAllContactIds();

  List<Long> getAllContactIdsByFilter(ContactFilterDto filter);

  List<ContactInfoDto> getMainInfos(Long id);

  @Transactional
  ResultListWrapper<ContactGridDto> getInvestorContacts(
      Long investorId, int pageNumber, int itemPerPage);

  Map<Long, List<ContactNameDto>> getContactsEmployedByInvestors(
      List<AfricinvestEntityDto> investorContactList);

  Map<Long, List<ContactNameDto>> getAllContactsEmployedByInvestors();

  List<ContactNameDto> getContactsById(List<Long> ids);

  List<ContactNameDto> getContactDtosByWord(String word);

  List<Contact> getContactByWord(String word);

  ResultListWrapper<ContactGridDto> getContactPageOutlook(
      ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig,
      AIUser... user);

  ResultListWrapper<ContactGridDto> getContactPageAtSpecificRevision(
      ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig,
      Integer revisionId);

  ResultListWrapper<ContactViewDto> getContactPage(
      int page,
      int itemPerPage,
      String sortField,
      String order,
      String groupByField,
      String searchTerm,
      ContactFilterDto filter);

  @Transactional
  ResultListWrapper<ContactGridDto> getFilteredContacts(
      ContactFilterDto filter, int pageNumber, int itemsPerPage);

  List<Contact> getContacts(ContactAgentFilterDTO filter, String searchTerm);

  List<ContactModelDTO> getContactForLLM(ContactAgentFilterDTO filter, String searchTerm);

  List<ContactNameModelDTO> getContactNames(ContactAgentFilterDTO filter, String searchTerm);

  List<EntityResponseModelDTO<ContactMiniModelDTO,KycContactModelDTO>>  getKycForLLM(ContactAgentFilterDTO filter);

}
