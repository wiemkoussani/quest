package com.africinvest.erp.service.Investor;

import com.africinvest.erp.agentic.model.fundRaising.FundRaisingModelDTO;
import com.africinvest.erp.agentic.model.investor.*;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.RelationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.*;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import com.africinvest.erp.exception.InvestorNotFoundException;
import java.util.List;
import javassist.NotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IInvestorService {

  InvestorDto saveInvestor(InvestorDto investorDto);

  InvestorDto getInvestorById(Long investorId, Integer revisionId)
      throws InvestorNotFoundException;

  List<InvestorDto> getInvestors();

  List<String> getAllInvestorNames () ;

  List<Long> findInvestorIdsByNames(List<String> names);


    ResultListWrapper<InvestorViewDto> getInvestorPage(InvestorFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig);

  BankAccountDto getBankAccountById(Long baId, Integer revNumber) throws NotFoundException;

  @Transactional
  RelationDto getRelationById(Long relationId, Integer revNumber) throws NotFoundException;


  List<DocumentDto> saveDocuments(Long investorId, List<DocumentDto> doc);


  void deleteInvestor(Long id);

  void updateInvestorStatus(Long id);

  void updateVehicleParentInvestorStatus(Long vehicleId, Long parentId);

  ResultListWrapper<InvestorGridDto> getCurrentInvestors(int pageNumber, int itemPerPage);

  ResultListWrapper<InvestorGridDto> getProspectiveInvestors(int pageNumber, int itemPerPage);


  List<ReportingDistributionPerStatusDto> getInvestorPerStatus();


  List<AfricinvestEntityDto> getInvestorsByIds(List<Long> ids);


  AfricinvestEntityDto getSummaryOfInvestorById(Long investorId);

    List<String> getAllInvestorNamesForModel();

    List<Investor> getInvestorsForModel(List<String> investorNames, InvestorFilterDto filter);
}
