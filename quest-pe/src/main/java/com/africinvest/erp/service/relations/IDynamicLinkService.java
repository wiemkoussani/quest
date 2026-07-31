package com.africinvest.erp.service.relations;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.dto.relations.DynamicLinkParametersDto;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.dto.relations.EntityRelatedDto;
import java.util.List;
import org.springframework.http.ResponseEntity;

public interface IDynamicLinkService {

  ResponseEntity<ResultListWrapper<DynamicRelationDto>> getDynamicLinks(
      Long contactId,
      DynamicRelationDto filter,
      int page,
      int itemPerPage,
      String sortField,
      String order,
      String groupByField,
      String searchTerm);

  ResponseEntity<ResultListWrapper<DynamicRelationDto>> getDynamicLinks(
      Long contactId,
      Long investorId,
      DynamicRelationDto filter,
      int page,
      int itemPerPage,
      String sortField,
      String order,
      String groupByField,
      String searchTerm);

  ResponseEntity<List<DynamicCategoryDto>> getAllCategories();

  void updateDynamicLink(DynamicLinkDto dynamicLinkDto);

  void updateUserDynamicLink(DynamicLinkDto dynamicLinkDto);

  List<DynamicRelationDto> findAllLinksBySummaryId(Long summaryId);

  EntityRelatedDto getEntityRelated(long dynamicLinkId, boolean isBidirectional);

  DynamicLinkParametersDto getDynamicLinkParameters();

  List<DynamicCategoryDto> findCategoriesByNames(List<String> names);
}
