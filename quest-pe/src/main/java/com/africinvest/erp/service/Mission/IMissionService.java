package com.africinvest.erp.service.Mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.dto.mission.MissionLabelDto;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IMissionService {

  ResultListWrapper<MissionDto> getAllMissions(Integer pageNo, Integer pageSize,
      SpecificationConfig specificationConfig);

  MissionDto saveMission(MissionDto missionDto);

  void deleteMission(Long id);

  MissionDto getMission(Long id);

  List<MissionLabelDto> getMissionByWord(String word);

  void updateFeedback(Long id, String feedback);

  @Transactional
  DocumentDto getMissionReportDocument(Long id);

  @Transactional
  DocumentDto getMissionExpenseDocument(Long id);

}

