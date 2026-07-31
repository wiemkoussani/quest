package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.ActivityMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.dto.mission.MissionLabelDto;
import com.africinvest.erp.repository.document.DocumentRepository;
import java.util.ArrayList;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class,
    uses = {TransportReservationMapper.class, OtherReservationMapper.class, BudgetMapper.class,
        RealTransportReservationMapper.class, RealOtherReservationMapper.class, ExpenseMapper.class,
        ActivityMapper.class, DocumentMapper.class, AIUserMapper.class, MissionAdvanceMapper.class})
public abstract class MissionMapper {

  @Autowired
  private DocumentRepository documentRepository;

  @Mapping(target = "expensesDto", source = "expenses")
  public abstract MissionDto missionToMissionDto(Mission mission);

  @Mapping(target = "documents", source = "missionDto", qualifiedByName = "getDocumentFromMissionDto")
  @Mapping(target = "activities", ignore = true)
  @Mapping(target = "missionAdvances", ignore = true)
  @Mapping(target = "realOtherReservation", ignore = true)
  @Mapping(target = "realTransportReservation", ignore = true)
  @Mapping(target = "budget", ignore = true)
  @Mapping(target = "justifications", ignore = true)
  @Mapping(target = "otherReservations", ignore = true)
  @Mapping(target = "transportReservations", ignore = true)

  public abstract Mission missionDtoToMission(MissionDto missionDto);

  public abstract MissionLabelDto missionToMissionLabelDto(Mission mission);

  public abstract Mission missionLabelDtoToMission(MissionLabelDto missionLabelDto);

  @Named("getDocumentFromMissionDto")
  protected List<Document> getDocumentFromMissionDto(MissionDto missionDto) {
    List<Document> documentList = new ArrayList<>();
    if (missionDto.getDocuments() != null) {
      for (DocumentDto doc : missionDto.getDocuments()) {
        Document document = documentRepository.findById(doc.getId()).orElse(null);
        if (document != null) {
          document.setExclusive(doc.isExclusive());
          documentList.add(document);
        }

      }
    }
    return documentList;
  }
}
