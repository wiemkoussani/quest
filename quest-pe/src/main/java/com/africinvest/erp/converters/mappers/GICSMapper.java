package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.domain.parameter.Industry;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.domain.parameter.SubIndustry;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.repository.commons.GICSRepository;
import com.africinvest.erp.service.impl.questConfig.QuestConfigServiceImpl;
import com.africinvest.erp.views.DealCompanyView;
import com.africinvest.erp.views.GICSParticipationView;
import com.africinvest.erp.views.GICSView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

@Mapper(config = GlobalMapperConfig.class)

public abstract class GICSMapper {
  private final CalculationKey calculationKey = CalculationKey.SECTORS_MODE;

  @Autowired
  protected GICSRepository gicsRepository;
  @Autowired
  private QuestConfigServiceImpl questConfigService;


  @Mapping(target = "name", source = "gics", qualifiedByName = "getNameFromGICS")
  @Mapping(target = "parent", source = "gics", qualifiedByName = "getGICSParent")
  public abstract GICSDto gicsToGICSDto(GICS gics);

  @Mapping(target = "genericName", source = "name")
  public abstract GICS gicsDtoToGICS(GICSDto gicsDto);


  @Mapping(target = "sector", source = "sectorDto")
  public abstract GICSParticipation gicsParticipationDtoToGICSParticipation(
      GICSParticipationDto gicsParticipationDto);


  @Mapping(target = "sectorDto", source = "sector.id", qualifiedByName = "getGICSDtoById")
  public abstract GICSParticipationDto gicsParticipationToGICSParticipationDto(
      GICSParticipation gicsParticipation);

  public abstract GICS GICSParticipationDtoToGIC(GICSParticipationDto GICSParticipationDto);

  public abstract List<GICS> GICSParticipationDtosToGICS(List<GICSParticipationDto> GICSParticipationDtos);

  @Named("getNameFromGICS")
  protected String getNameFromGICS(GICS gics) {
    if (gics instanceof SubIndustry industry) {
      return industry.getName() != null ? industry.getName() : gics.getGenericName();
    }
    if (gics instanceof Industry industry) {
      return industry.getName() != null ? industry.getName() : gics.getGenericName();
    }
    if (gics instanceof GroupIndustry industry) {
      return industry.getName() != null ? industry.getName() : gics.getGenericName();
    }
    if (gics instanceof Sector sector) {
      return sector.getName() != null ? sector.getName() : gics.getGenericName();
    }
    return null;
  }

  @Named("getGICSDtoById")
  protected GICSDto getGICSDtoById(Long id) {
    return gicsToGICSDto(gicsRepository.findById(id).orElse(null));
  }

  @Named("getGICSParent")
  protected GICSDto getGICSParent(GICS gics) {
    if (gics instanceof SubIndustry si) {
      return gicsToGICSDto(si.getIndustry());

    }
    if (gics instanceof Industry i) {
      return gicsToGICSDto(i.getGroupIndustry());
    }
    if (gics instanceof GroupIndustry gi) {
      return gicsToGICSDto(gi.getSector());
    }
    return null;
  }
  @Named("getCompanySectors")
  public Set<GICSDto> getCompanySectors(Company company) {
    Set<GICSDto> sectors = new HashSet<>();
    if (company.getSectors() != null && questConfigService.isApplicableValue(calculationKey,
            CalculationMode.GICS_SECTOR)) {
      for (GICSParticipation participation : company.getSectorsParticipation()) {
        company.getSectors().stream()
                .filter(sctr -> Objects.equals(sctr.getId(), participation.getSector().getId()))
                .findFirst()
                .ifPresent(sector -> sectors.add(gicsToGICSDto(sector)));
      }
    }
    if (company.getCompanySector() != null && questConfigService.isApplicableValue(calculationKey,
            CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      for (GICS gics : company.getCompanySector()) {
        sectors.add(gicsToGICSDto(gics));
      }
    }
    return sectors;

  }

  @Named("getCompanySectors")
  public Set<GICSView> getCompanySectors(DealCompanyView company) {
    Set<GICSView> sectors = new HashSet<>();
    if (company.getSectors() != null && questConfigService.isApplicableValue(calculationKey,
            CalculationMode.GICS_SECTOR)) {
      for (GICSParticipationView participation : company.getSectorsParticipation()) {
        company.getSectors().stream()
                .filter(sctr -> Objects.equals(sctr.getId(), participation.getSector().getId()))
                .findFirst()
                .ifPresent(sector -> sectors.add(sector));
      }
    }
    if (company.getCompanySector() != null && questConfigService.isApplicableValue(calculationKey,
            CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      for (GICSView gics : company.getCompanySector()) {
        sectors.add(gics);
      }
    }
    return sectors;

  }
  @Named("getCompanySectorNames")
  public Set<String> getCompanySectorNames(Company company) {
    Set<String> sectors = new HashSet<>();
    if (company.getSectors() != null && questConfigService.isApplicableValue(calculationKey,
            CalculationMode.GICS_SECTOR)) {
      for (GICSParticipation participation : company.getSectorsParticipation()) {
        company.getSectors().stream()
                .filter(sctr -> Objects.equals(sctr.getId(), participation.getSector().getId()))
                .findFirst()
                .ifPresent(sector -> sectors.add(getNameFromGICS(sector)));
      }
    }
    if (company.getCompanySector() != null && questConfigService.isApplicableValue(calculationKey,
            CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      for (GICS gics : company.getCompanySector()) {
        sectors.add(getNameFromGICS(gics));
      }
    }
    return sectors;

  }


  public abstract GICS GICSViewTOGICS(GICSView gics);

  public abstract GICSParticipation GICSParticipationViewToGICSParticipation(GICSParticipationView gicsParticipationView);
}
