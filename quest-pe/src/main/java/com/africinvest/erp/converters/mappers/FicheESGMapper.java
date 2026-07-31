package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.FicheESGModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.dto.esg.FicheESGDto;
import org.mapstruct.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(config = GlobalMapperConfig.class, uses = {APSMapper.class, ASDGMapper.class,
    EnhancementMapper.class, RiskRatingMapper.class, VisitMapper.class, IncidentMapper.class,
    ContactMapper.class, CertificationMapper.class, ParameterMapper.class,
    SiteLocationMapper.class, RiskLevelsMapper.class,
    SubmittedFormMapper.class, DocumentMapper.class})

public abstract class FicheESGMapper {


  @Mapping(target = "investmentDate", ignore = true)
  public abstract FicheESGDto ficheESGToFicheESGDto(FicheESG ficheEsg);

  @AfterMapping
  protected FicheESGDto ficheESGToFicheESGDtoAfterMapping(@MappingTarget FicheESGDto ficheESGDto) {
    Collections.sort(ficheESGDto.getEnhancements(),
        (o1, o2) -> o1.getYear() > o2.getYear() ? -1 : 1);
    Collections.sort(ficheESGDto.getVisitHistory(),
        (vis1, vis2) -> vis1.getDate().getTime() > vis2.getDate().getTime() ? -1 : 1);
    return ficheESGDto;
  }

  @Mapping(target = "id", ignore = true)
  public abstract FicheESGDto ficheESGDtoToFicheESGDtoNoId(FicheESGDto ficheESGDto);


  @Mapping(target = "certifications", ignore = true)
  @Mapping(target = "contacts", ignore = true)
  @Mapping(target = "enhancements", ignore = true)
  @Mapping(target = "investmentDate", ignore = true)
  @Mapping(target = "incidents", ignore = true)
  @Mapping(target = "riskRatings", ignore = true)
  @Mapping(target = "visitHistory", ignore = true)
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "sitesLocation", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  public abstract FicheESG ficheESGDtoToFicheESG(FicheESGDto ficheEsgDto);

  @Mapping(target = "investmentDate", source = "ficheESG.investmentDate")
  @Mapping(target = "actionPlanDate", source = "ficheESG.actionPlanDate")
  @Mapping(target = "actionPlanStatus", source = "ficheESG.actionPlanStatus.value")
  @Mapping(target = "scoringAtEntry", source = "ficheESG.scoringAtEntry.value")
  @Mapping(target = "currentScoring", source = "ficheESG.currentScoring.value")
  @Mapping(target = "gradeAtEntry", source = "ficheESG.gradeAtEntry.value")
  @Mapping(target = "currentGrade", source = "ficheESG.currentGrade.value")
  @Mapping(target = "environmentalRisk", source = "ficheESG.riskLevels.environmentalRisk.value")
  @Mapping(target = "socialRisk", source = "ficheESG.riskLevels.socialRisk.value")
  @Mapping(target = "governanceRisk", source = "ficheESG.riskLevels.governanceRisk.value")
  @Mapping(target = "companyName", source = "ficheESG.company.name")
  @Mapping(target = "country", source = "ficheESG.company.fullAddress.country.genericName")
  @Mapping(target = "environmentalCategory", source = "ficheESG", qualifiedByName = "getEAndGCategoryValue")
  @Mapping(target = "sectors", source = "ficheESG.company.companySector", qualifiedByName = "sectorsToStrings")
  @Mapping(target = "impactThesis", source = "deal.impactThesis")
  @Mapping(target = "investmentAmount", source = "deal.firstInvestment.investmentSize")
  public abstract FicheESGModelDTO toFicheESGModelDto(FicheESG ficheESG, Deal deal);

  @Named("getEAndGCategoryValue")
  public String getEAndGCategoryValue(FicheESG ficheESG) {
    if (ficheESG == null || ficheESG.getEAndgCategory() == null) return null;
    return ficheESG.getEAndgCategory().getValue();
  }

  @Named("sectorsToStrings")
  public List<String> sectorsToStrings(List<GICS> sectors) {
    if (sectors == null) return List.of();
    return sectors.stream()
            .map(GICS::getGenericName)
            .collect(Collectors.toList());
  }

}
