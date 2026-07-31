package com.africinvest.erp.service.Company;

import com.africinvest.erp.agentic.model.alert.AlertModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.domain.company.AlertParameters;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDelegationDto;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.company.AlertParametersDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public interface IAlertService {

  List<AlertModelDTO> getAlertsForModel(AlertFilter filter, String alertType);

  public ResultListWrapper<AlertDto> getFiltredAlert(AlertFilter alert, int pageNumber,
                                                     int itemsPerPage);

  public AlertParameters getAlertFilterParameter();


  @Transactional
  AlertDto getAlert(Long alertId, Integer revisionNumber) throws FundRaisingNotFoundException;

  public AlertParametersDto getAlertParameters();

  @Transactional
  void migrateAlertRelatedTo();

  List<com.africinvest.erp.agentic.model.investor.AlertModelDTO> getAlertsPageModel(AlertFilter filter ) ;

  @Transactional
  void migrateAlertAssignees() throws DealNotFoundException;


  public ResultListWrapper<AlertDto> getDealAlerts(Long dealId, int pageNumber, int itemPerPage,
                                                   String displayAlertsParam) throws DealNotFoundException;

  ResultListWrapper<AlertDto> getCompanyAlerts(Long companyId, int pageNumber, int itemPerPage,
                                               String displayAlertsParam);

  ResultListWrapper<AlertDto> getAlertsPage(AlertFilter filter, PageRequest page,
                                            SpecificationConfig specificationConfig, String alertType);

  public List<EventCalendarDto> getEventsBetweenDates(Date startDate, Date endDate);

  public List<EventCalendarDto> getEventsByRelatedToAndBetweenDates(Date startDate, Date endDate, List<AfricinvestEntityDto> relatedToList);

  Long getAlertPermissionLevel(long id);

  void forwardAlert(AlertDelegationDto alertDelegationDto);
}
