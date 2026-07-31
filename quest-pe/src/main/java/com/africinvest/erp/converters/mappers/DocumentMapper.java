package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.investor.InvestorDocumentModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class, AIUserMapper.class, RoleMapper.class,
    FundDocumentMapper.class})

public interface DocumentMapper {

  /**
   * Converts an {@link AiDocumentDTO} into a {@link Document} entity.
   *
   * @param aiDocumentDTO the DTO containing AI-related document info
   * @return the corresponding Document entity
   */
  Document aiDocumentDTOToDocument(AiDocumentDTO aiDocumentDTO);

  /**
   * Converts a {@link Document} entity into an {@link AiDocumentDTO}.
   *
   * @param document the Document entity
   * @return the corresponding AiDocumentDTO for AI/QuestAI processing
   */
  AiDocumentDTO documentToAiDocumentDTO(Document document);

  @Mapping(target = "owner", ignore = true)
  Document documentDtoToDocument(DocumentDto documentDto);

  @Mapping(target = "dealId", source = "deal.id")
  @Mapping(target = "owner", source = "owner", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "africInvestEntityDto", source = "africinvestEntity")
  DocumentDto documentToDocumentDto(Document document);

  @Mapping(target = "dealId", source = "deal.id")
  DocumentLiteDto documentToDocumentLiteDto(Document document);

  @Mapping(target = "africInvestEntityDto", source = "document", qualifiedByName = "getAfricInvestEntityDtoFromDocument")
  @Mapping(target = "versions", ignore = true)
  DocumentDto documentToDocumentDto(Document document, @Context boolean isEsgDocument);

  List<DocumentDto> documentListToDocumentDtoList(List<Document> list);

  List<Document> documentDtoListToDocumentList(List<DocumentDto> list);

  @Named("mapDocumentOwner")
  default String mapDocumentOwner(AIUser owner) {
    if (owner == null) return null;
    return owner.getFirstName() + " " + owner.getLastName();
  }

  @Named("copyDocument")
  @Mapping(target = "id", ignore = true)
  Document copyDocument(Document document);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "dealId", ignore = true)
  DocumentDto documentDtoToDocumentDtoNoId(DocumentDto documentDto);

  List<DocumentDto> documentDtoListToDocumentDtoNoIdList(List<DocumentDto> documentDtoList);


  DocumentSourceDto documentSourceToDocumentSourceDto(DocumentSource documentSource);

  DocumentSource documentSourceDtoToDocumentSource(DocumentSourceDto documentSourceDto);

  List<DocumentSourceDto> documentSourceListToDocumentSourceDtoList(List<DocumentSource> documentSources);

  List<DocumentSource> documentSourceDtoListToDocumentSourceList(List<DocumentSourceDto> documentSourceDtos);

  DocumentSourceNameDto documentSourceToDocumentSourceNameDto(DocumentSource documentSource);

  List<DocumentSourceNameDto> documentSourceListToDocumentSourceNameDtoList(List<DocumentSource> documentSources);

  @Mapping(target = "name", source = "name")
  @Mapping(target = "description", source = "description")
  @Mapping(target = "summary", source = "summary")
  @Mapping(target = "year", source = "year")
  @Mapping(target = "docDate", source = "docDate")
  @Mapping(target = "uploadDate", source = "uploadDate")
  @Mapping(target = "categories", source = "categories", qualifiedByName = "categoriesToStrings")
  @Mapping(target = "documentSource", source = "documentSource.sectionName")
  @Mapping(target = "relatedTo", source = "relatedTo", qualifiedByName = "mapRelatedToNames")
  DocumentModelDTO documentToDocumentModelDto(Document document);

  List<DocumentModelDTO> documentListToDocumentModelDtoList(List<Document> documents);

  @Named("categoriesToStrings")
  default List<String> categoriesToStrings(Set<EdmCategory> categories) {
    if (categories == null) return List.of();
    return categories.stream()
            .map(EdmCategory::getName)
            .collect(Collectors.toList());
  }

  @Named("mapRelatedToNames")
  default List<String> mapRelatedToNames(Set<AfricinvestEntitySummary> relatedTo) {
    if (relatedTo == null) return List.of();
    return relatedTo.stream().map(AfricinvestEntitySummary::getName).toList();
  }
}
