package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.rbac.FundDocumentCategoryAccess;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.fund.FundDocumentAccessConfigDto;
import com.africinvest.erp.dto.fund.FundDocumentDto;
import java.util.Set;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class, RoleMapper.class,
    AIUserMapper.class})
public abstract class FundDocumentMapper {

  @Autowired
  protected AfricinvestEntityMapper africinvestEntityMapper;

  @Mapping(target = "africInvestEntityDto", source = "africinvestEntity")
  public abstract FundDocumentDto documentToFundDocumentDto(Document fundDocument);

  @Mapping(target = "africInvestEntityDto", source = "document", qualifiedByName = "getAfricInvestEntityDtoFromDocument")
  @Mapping(target = "versions", ignore = true)
  public abstract FundDocumentDto documentToFundDocumentDto(Document document,
      @Context boolean isEsgDocument);

  @Mapping(target = "folders", ignore = true)
  public abstract EdmCategoryDto edmCategoryToEdmCategoryDto(EdmCategory edmCategory);

  @Mapping(target = "folders", ignore = true)
  public abstract EdmCategory edmCategoryDtoToEdmCategory(EdmCategoryDto edmCategoryDto);

  public abstract Set<EdmCategoryDto> edmCategoryToEdmCategoryDto(Set<EdmCategory> edmCategories);

  public abstract Set<EdmCategory> edmCategoryDtoToEdmCategory(Set<EdmCategoryDto> edmCategoryDtos);

  public abstract FundDocumentAccessConfigDto fundDocumentAccessConfigToFundDocumentAccessConfigDto(
      FundDocumentAccessConfig fundDocumentAccessConfig);

  @Mapping(target = "relatedTo", ignore = true)
  @Mapping(target = "categories", ignore = true)
  @Mapping(target = "versions", ignore = true)
  @Mapping(target = "description", ignore = true)
  public abstract Document fundDocumentDtoToDocument(FundDocumentDto fundDocumentDto);


  @Mapping(target = "id", ignore = true)
  protected abstract EdmCategoryDto fundDocumentCategoryAccessToEdmCategoryDtoLocal(
      @MappingTarget EdmCategoryDto edmCategoryDto,
      FundDocumentCategoryAccess fundDocumentCategoryAccess);

  public EdmCategoryDto fundDocumentCategoryAccessToEdmCategoryDto(
      FundDocumentCategoryAccess fundDocumentCategoryAccess) {
    EdmCategoryDto edmCategoryDto = edmCategoryToEdmCategoryDto(
        fundDocumentCategoryAccess.getCategory());
    return fundDocumentCategoryAccessToEdmCategoryDtoLocal(edmCategoryDto,
        fundDocumentCategoryAccess);
  }


  @Named("getAfricInvestEntityDtoFromDocument")
  protected AfricinvestEntityDto getAfricInvestEntityDtoFromDocument(Document document,
      @Context boolean isEsgDocument) {
    return africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(
        (isEsgDocument) ? document.getEsgCompany() : document.getCompany());
  }

}
