package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.mission.MissionRequestDto;
import com.africinvest.erp.repository.document.DocumentRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

@Mapper(config = GlobalMapperConfig.class,
    uses = {TransportReservationMapper.class, OtherReservationMapper.class, BudgetMapper.class,
        DocumentMapper.class, AIUserMapper.class})
public abstract class MissionRequestMapper {

  @Autowired
  private DocumentRepository documentRepository;

  @Mapping(target = "missionTaskId", source = "missionRequest", qualifiedByName = "getMissionTaskId")
  public abstract MissionRequestDto missionRequestToMissionRequestDto(
      MissionRequest missionRequest);


  @Mapping(target = "documents", source = "missionRequestDto", qualifiedByName = "getDocumentFromMissionRequestDto")
  @Mapping(target = "transportReservations", ignore = true)
  @Mapping(target = "otherReservations", ignore = true)
  @Mapping(target = "justifications", ignore = true)
  @Mapping(target = "budget", ignore = true)
  public abstract MissionRequest missionRequestDtoToMissionRequest(
      MissionRequestDto missionRequestDto);

  @Named("getDocumentFromMissionRequestDto")
  protected List<Document> getDocumentFromMissionRequestDto(MissionRequestDto missionRequestDto) {
    List<Document> documentList = new ArrayList<>();
    if (missionRequestDto.getDocuments() != null) {
      for (DocumentDto doc : missionRequestDto.getDocuments()) {
        Document document = documentRepository.findById(doc.getId()).orElse(null);
        if (document != null) {
          document.setExclusive(doc.isExclusive());
          documentList.add(document);
        }

      }
    }
    return documentList;
  }

  @Named("getMissionTaskId")
  protected Long getMissionTaskId(MissionRequest missionRequest) {
    if (missionRequest.getTask() != null)
      return missionRequest.getTask().getId();
    return null;
  }
}
