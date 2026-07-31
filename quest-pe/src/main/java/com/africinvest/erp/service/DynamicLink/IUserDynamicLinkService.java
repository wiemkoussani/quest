package com.africinvest.erp.service.DynamicLink;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.dto.relations.UserDynamicLinkFilter;

public interface IUserDynamicLinkService {

  ResultListWrapper<DynamicRelationDto> getUserDynamicLinksPage(Long userId, int page, int itemPerPage, UserDynamicLinkFilter filter);
}
