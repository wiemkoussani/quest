package com.africinvest.erp.service.Crm;

import com.africinvest.erp.dto.relations.DynamicLinkDto;
import java.util.Set;

public interface IContactLinksService {

  Set<DynamicLinkDto> getAllContactLinks(Long id, Integer revisionId);

}
