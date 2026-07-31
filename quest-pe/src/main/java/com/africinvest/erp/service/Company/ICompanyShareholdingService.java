package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.dto.shareholding.ShareholderParametersDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStatsDto;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import java.util.Date;
import java.util.List;

public interface ICompanyShareholdingService {

  public ShareholderDto saveCompanyShareholder(Long dealId, ShareholderDto shareholderDto,
      List<Long> ids)
      throws DealNotFoundException, CompanyNotFoundException;

  public ShareholdingStatsDto saveCompanyShareholdingStats(Long dealId,
      ShareholdingStatsDto shareholdingStatsDto)
      throws DealNotFoundException, CompanyNotFoundException;

  public ShareholderParametersDto getShareholderParameters();

  public List<ShareholderDto> getCompanyShareholders(Long id, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException;

  public ShareholdingStatsDto getCompanyShareholdingStats(Long id, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException;

  public void deleteShareholding(Long id);

  ShareholdingStatsDto saveShareholdingStats(Long companyId,
      ShareholdingStatsDto shareholdingStatsDto)
      throws CompanyNotFoundException;

  ShareholdingStatsDto getShareholdingStats(Long id) throws CompanyNotFoundException;

  ShareholderDto saveShareholder(Long companyId, ShareholderDto shareholderDto, List<Long> ids)
      throws CompanyNotFoundException;

  List<ShareholderDto> getOrdredSpvShareholdersByShareholding(Shareholding shareholding);

  List<ShareholderDto> getShareholders(Long id) throws CompanyNotFoundException;

  Long getTotalNumberOfSharesByCompany(Long companyId, Date calculationDate,
      DataFetchModeEnum fetchMode);

  Long getNumberOfSharesByComanyAndShareholder(Long companyId, Long ShareholderId,
      Date calculationDate,
      DataFetchModeEnum fetchMode);

  DocumentDto saveShareholderDocument(Long companyId, DocumentDto document)
      throws CompanyNotFoundException;

  List<DocumentDto> getShareholderDocuments(Long id) throws CompanyNotFoundException;

  DocumentDto saveAffiliateDocument(Long companyId, DocumentDto document)
      throws CompanyNotFoundException;

  List<DocumentDto> getAffiliateDocuments(Long id) throws CompanyNotFoundException;

  public void saveDealShareholdersInvestorDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity,
      Company company);

  public void saveDealShareholdersFundDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity,
      Company company);

  public void saveDealShareholdersCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity);

  public void saveDealShareholdersContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity);
}
