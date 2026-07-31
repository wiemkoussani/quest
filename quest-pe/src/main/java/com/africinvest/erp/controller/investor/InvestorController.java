package com.africinvest.erp.controller.investor;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.dto.crm.RelationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import com.africinvest.erp.dto.investor.InvestorGridDto;
import com.africinvest.erp.dto.investor.InvestorViewDto;
import com.africinvest.erp.dto.notice.NoticeInvestorDto;
import com.africinvest.erp.dto.notice.NoticePDFInfoDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.exception.InvestorNotFoundException;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.Crm.IContactSearchService;
import com.africinvest.erp.service.DynamicLink.IInvestorDynamicLinkService;
import com.africinvest.erp.service.Fund.IFundRaisingService;
import com.africinvest.erp.service.Fund.IFundShareholdingService;
import com.africinvest.erp.service.Investor.IInvestorNoticeService;
import com.africinvest.erp.service.Investor.IInvestorService;
import java.util.Date;
import java.util.List;
import java.util.Set;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors")
public class InvestorController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IInvestorService investorService;
  private final IInvestorDynamicLinkService investorDynamicLinkService;
  private final IFundShareholdingService fundShareholdingService;
  private final IContactSearchService contactSearchService;
  private final IFundRaisingService fundRaisingService;
  private final IInvestorNoticeService investorNoticeService;
  private final IComplianceRuleService ruleService;

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addInvestor')")
  public ResponseEntity<InvestorDto> saveInvestor(@RequestBody InvestorDto investorDto) {
    ResponseEntity<InvestorDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (investorDto != null) {
      responseEntity = new ResponseEntity<>(investorService.saveInvestor(investorDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @PutMapping()
  public ResponseEntity<InvestorDto> updateInvestor(@RequestBody InvestorDto investorDto) {
    ResponseEntity<InvestorDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (investorDto != null) {
      responseEntity = new ResponseEntity<>(investorService.saveInvestor(investorDto),
          HttpStatus.OK);
    }
    return responseEntity;
  }

  @GetMapping(value = "/{investorId}")
  public ResponseEntity<InvestorDto> getInvestor(@PathVariable Long investorId) {
    ResponseEntity<InvestorDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      if (investorId != null) {
        responseEntity = new ResponseEntity<>(
            investorService.getInvestorById(investorId, null), HttpStatus.OK);
      }
    } catch (InvestorNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @GetMapping(value = "/{investorId}/revision/{revisionId}")
  public ResponseEntity<InvestorDto> getInvestorAtSpecificRevision(@PathVariable Long investorId,
      @PathVariable Integer revisionId) {
    ResponseEntity<InvestorDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      if (investorId != null) {
        responseEntity = new ResponseEntity<>(
            investorService.getInvestorById(investorId, revisionId), HttpStatus.OK);
      }
    } catch (InvestorNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<InvestorViewDto>> getInvestorsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody InvestorFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    ResponseEntity<ResultListWrapper<InvestorViewDto>> result;

    if (filter.getRuleId() == -1) {
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
          groupByField, searchTerm);
      result = new ResponseEntity<>(
          investorService.getInvestorPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
    } else {
      ResultListWrapper<InvestorViewDto> objects = ruleService.applyRulePageByIdWithConvertion(
          filter.getRuleId(), pageRequest, filter.isApplyAccessRights());
      result = new ResponseEntity<>(objects, HttpStatus.OK);
    }
    return result;
  }


  @GetMapping(value = "/relation/{relationId}")
  public ResponseEntity<RelationDto> getRelationById(@PathVariable Long relationId) {
    ResponseEntity<RelationDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      if (relationId != null) {
        responseEntity = new ResponseEntity<>(
            investorService.getRelationById(relationId, null), HttpStatus.OK);
      }
    } catch (NotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }


  @GetMapping(value = "/{investorId}/contacts")
  public ResponseEntity<ResultListWrapper<ContactGridDto>> getInvestorContacts(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        contactSearchService.getInvestorContacts(investorId, pageNumber, itemPerPage), HttpStatus.OK);

  }

  @GetMapping(value = "/{investorId}/fund-raising-opportunities")
  public ResponseEntity<ResultListWrapper<FundRaisingDto>> getInvestorFundRaisingOpportunities(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        fundRaisingService.getInvestorFundRaisingOpportunities(investorId, pageNumber, itemPerPage),
        HttpStatus.OK);

  }


  /**** Document ****/
  @PostMapping(value = "/{id}/documents")
  public ResponseEntity<List<DocumentDto>> saveDocuments(@PathVariable Long id,
      @RequestBody List<DocumentDto> document) {
    return new ResponseEntity<>(investorService.saveDocuments(id, document),
        HttpStatus.CREATED);

  }

  @GetMapping(value = "/{investorId}/summary/page")
  public ResponseEntity<ResultListWrapper<FundShareholdingDto>> getInvestorSummaryPage(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "date", required = false) Long calculationDate) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundShareholdingService.getFundShareholdingsByInvestorIdPage(investorId, page, itemPerPage,
            date), HttpStatus.OK);
  }

  @GetMapping(value = "/{investorId}/summary")
  public ResponseEntity<ResultListWrapper<FundShareholdingDto>> getInvestorSummary(
      @PathVariable Long investorId,
      @RequestParam(name = "date", required = false) Long calculationDate) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    return new ResponseEntity<>(
        fundShareholdingService.getFundShareholdingsByInvestorId(investorId,
            date), HttpStatus.OK);
  }

  @GetMapping(value = "/prospectives")
  public ResponseEntity<ResultListWrapper<InvestorGridDto>> getProspectiveInvestors(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorService.getProspectiveInvestors(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/current")
  public ResponseEntity<ResultListWrapper<InvestorGridDto>> getCurrentInvestors(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorService.getCurrentInvestors(page, itemPerPage), HttpStatus.OK);
  }


  @PostMapping(value = "/ids")
  @ResponseStatus(value = HttpStatus.OK)
  public ResponseEntity<List<AfricinvestEntityDto>> getInvestorsByIds(@RequestBody List<Long> ids) {

    return new ResponseEntity<>(investorService.getInvestorsByIds(ids),
        HttpStatus.OK);
  }

  @PostMapping(value = "/funds/{fundId}")
  public ResponseEntity<List<NoticeInvestorDto>> getInvestorsByFund(@PathVariable Long fundId,
      @RequestBody NoticePDFInfoDto infoDto) {
    return new ResponseEntity<>(
        investorNoticeService.getNoticeInvestorsByFundId(infoDto, fundId), HttpStatus.CREATED);

  }

  @DeleteMapping(value = "/{investorId}")
  @PreAuthorize(value = "hasPermission(#user,'removeInvestor')")
  public void deleteCompanyInvestor(@PathVariable Long investorId) {
    investorService.deleteInvestor(investorId);
  }

  @GetMapping(value = "/{id}/links")
  public ResponseEntity<Set<DynamicLinkDto>> getAllInvestorLinks(@PathVariable Long id)
      throws InvestorNotFoundException {
    return new ResponseEntity<>(investorDynamicLinkService.getInvestorLinks(id), HttpStatus.OK);
  }

  @GetMapping("{investorId}/entity-summary")
  public ResponseEntity<AfricinvestEntityDto> getSummaryOfInvestor(@PathVariable Long investorId) {
    AfricinvestEntityDto fundSummary = investorService.getSummaryOfInvestorById(investorId);
    if (fundSummary != null) {
      return new ResponseEntity<>(fundSummary, HttpStatus.OK);
    }
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }
}
