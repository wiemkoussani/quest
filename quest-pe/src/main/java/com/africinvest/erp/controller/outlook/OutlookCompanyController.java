package com.africinvest.erp.controller.outlook;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.company.CompanyShortNameDto;
import com.africinvest.erp.dto.company.CompanySummaryDto;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.company.OutlookCompanySummaryParametersDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Company.ICompanyMeetingService;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.outlook.IOutlookCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/outlook/companies")
public class OutlookCompanyController {

  private final IOutlookCompanyService outlookCompanyService;
  private final ICompanyMeetingService companyMeetingService;
  private final AIUserService aiUserService;

  @GetMapping(value = "/parameters")
  public ResponseEntity<OutlookCompanySummaryParametersDto> getCompanyParameters() {
    return new ResponseEntity<>(
        outlookCompanyService.getCompanyParameters(), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<CompanySummaryDto> saveCompany(@RequestBody CompanySummaryDto company)
      throws WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException {
    return new ResponseEntity<>(outlookCompanyService.saveCompany(company),
        HttpStatus.CREATED);
  }

  @PostMapping(value = "/{companyId}/meeting")
  public ResponseEntity<MeetingDto> saveCompanyMeeting(ServletRequest req,
                                                       @PathVariable Long companyId,
                                                       @RequestBody MeetingDto meeting) {
    HttpServletRequest request = (HttpServletRequest) req;
    AIUser user = (AIUser) aiUserService.loadUserByUsername(request.getUserPrincipal().getName());
    ResponseEntity<MeetingDto> responseEntity = null;
    try {
      responseEntity = new ResponseEntity<>(
          companyMeetingService.saveMeetingByEntity(companyId, meeting, user),
          HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }


  @GetMapping(value = "/in-portfolio")
  public List<CompanyShortNameDto> findCompaniesInPortfolio() {
    return outlookCompanyService.getCompaniesInPortfolio();
  }

  @GetMapping(value = "/meetings")
  public List<MeetingDto> findMeetingsCompanies() {
    return outlookCompanyService.findMeetingsCompanies();
  }


}
