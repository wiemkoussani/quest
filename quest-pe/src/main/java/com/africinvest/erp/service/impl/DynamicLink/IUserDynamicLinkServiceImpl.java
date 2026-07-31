package com.africinvest.erp.service.impl.DynamicLink;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.dynamicLink.DynamicLinkMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.dto.relations.UserDynamicLinkFilter;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.repository.specification.UserDynamicLinkSpecification;
import com.africinvest.erp.service.DynamicLink.IUserDynamicLinkService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class IUserDynamicLinkServiceImpl implements IUserDynamicLinkService {

  private final UserDynamicLinkRepository userDynamicLinkRepository;
  private final DynamicLinkMapper dynamicLinkMapper;


  @Override
  public ResultListWrapper<DynamicRelationDto> getUserDynamicLinksPage(Long userId, int page, int itemPerPage,
      UserDynamicLinkFilter filter) {
    List<DynamicRelationDto> dtoList = new ArrayList<>();
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig();

    List<AfricinvestEntityEnumType> enumList = this.getAfricinvestEntityEnumTypes(filter);
    List<String> relationTypes = filter.getRelationTypes();
    List<String> entityNames = filter.getEntityNames();
    Specification<UserDynamicLink> specification = Specification.where(
        new EntitySpecification<>(new UserDynamicLinkSpecification(userId, enumList, relationTypes, entityNames), specificationConfig));
    List<UserDynamicLink> userDynamicLinks = userDynamicLinkRepository.findAll(specification, pageRequest).getContent();
    Long count = userDynamicLinkRepository.count(specification);
    for (UserDynamicLink userDynamicLink : userDynamicLinks) {
      dtoList.add(dynamicLinkMapper.userDynamicLinkToDynamicRelationDto(userDynamicLink));
    }

    return new ResultListWrapper<>(count, dtoList);
  }


  private List<AfricinvestEntityEnumType> getAfricinvestEntityEnumTypes(UserDynamicLinkFilter filter) {
    List<AfricinvestEntityEnumType> enumList = new ArrayList<>();
    if (filter != null) {
      if (!filter.getEntityTypes().isEmpty()) {
        List<String> typesAsStrings = filter.getEntityTypes();
        enumList = typesAsStrings.stream()
            .filter(type -> Arrays.stream(AfricinvestEntityEnumType.values())
                .anyMatch(e -> e.name().equals(type)))
            .map(AfricinvestEntityEnumType::valueOf)
            .collect(Collectors.toList());
      }
    }
    return enumList;
  }
}
