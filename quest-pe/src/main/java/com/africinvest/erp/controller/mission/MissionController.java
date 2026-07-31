package com.africinvest.erp.controller.mission;


import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.dto.mission.MissionLabelDto;
import com.africinvest.erp.dto.task.MissionTaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.Commons.ITaskService;
import com.africinvest.erp.service.Crm.IActivitySearchService;
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.Mission.IMissionService;
import com.africinvest.erp.service.edm.IEdmService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/missions")
public class MissionController {

  private final IMissionService missionService;
  private final IEdmService edmService;
  private final IActivityService activityService;
  private final ITaskService taskService;
  private final IActivitySearchService activitySearchService;


  @PostMapping()
  public ResponseEntity<MissionDto> postMission(@RequestBody MissionDto mission) {
    ResponseEntity<MissionDto> missionDto = null;
    if (mission != null) {
      missionDto = new ResponseEntity<>(missionService.saveMission(mission),
          HttpStatus.CREATED);
    }
    return missionDto;
  }

  @DeleteMapping(value = "/{missionId}")
  public void deleteMission(@PathVariable Long missionId) {
    missionService.deleteMission(missionId);
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<MissionDto>> getAllMissionRequests(
      @RequestParam(name = "page", defaultValue = "0") int page,
      @RequestParam(name = "itemPerPage", defaultValue = "15") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {

    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    ResultListWrapper<MissionDto> missions = missionService.getAllMissions(page, itemPerPage,
        specificationConfig);

    return new ResponseEntity<>(missions, HttpStatus.OK);
  }

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<MissionDto> getMission(@PathVariable Long id) {
    ResponseEntity<MissionDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {

      MissionDto missionDto = missionService.getMission(id);
      return new ResponseEntity<>(missionDto, HttpStatus.OK);

    }
    return response;
  }

  @PostMapping(value = "/documents/page/{id}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> findDocumentsByMission(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody DocumentsFilterDto filter,
      @PathVariable Long id) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(edmService.findDocumentsPageByMission(filter, pageRequest, specificationConfig, id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/activities/{id}")
  public ResponseEntity<List<ActivityDto>> findActivitiesByMission(@PathVariable Long id) {
    return new ResponseEntity<>(activitySearchService.getActivitiesByMissionId(id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/search")
  public ResponseEntity<List<MissionLabelDto>> findMissionByWord(@RequestParam String word) {
    return new ResponseEntity<>(missionService.getMissionByWord(word),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{id}/feedback")
  public void updateFeedbackMission(@PathVariable Long id, @RequestBody String feedback) {
    missionService.updateFeedback(id, feedback);
  }

  @PostMapping(value = "/{id}/submit")
  public ResponseEntity<MissionTaskDto> submitMissionValidator(@RequestBody AIUserDto validator,
      @PathVariable Long id) {
    return new ResponseEntity<>(taskService.submitMission(id, validator),
        HttpStatus.OK);

  }

  @GetMapping(value = "/documents/{id}")
  public ResponseEntity<DocumentDto> printMissionReport(@PathVariable Long id) {
    return new ResponseEntity<>(missionService.getMissionReportDocument(id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/expenses/document/{id}")
  public ResponseEntity<DocumentDto> printMissionExpensesReport(@PathVariable Long id) {
    return new ResponseEntity<>(missionService.getMissionExpenseDocument(id),
        HttpStatus.OK);
  }

}