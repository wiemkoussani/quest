package com.africinvest.erp.service.impl.Financial;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.FinancialMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.financial.Financial;
import com.africinvest.erp.domain.financial.FinancialBanking;
import com.africinvest.erp.domain.financial.FinancialClassic;
import com.africinvest.erp.domain.financial.FinancialInsurance;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.financial.*;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.financial.FinancialBankingRepository;
import com.africinvest.erp.repository.financial.FinancialClassicRepository;
import com.africinvest.erp.repository.financial.FinancialInsuranceRepository;
import com.africinvest.erp.repository.financial.FinancialRepository;
import com.africinvest.erp.service.Financial.IFinancialService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FinancialServiceImpl implements IFinancialService {

  private final SessionBean sessionBean;
  private final DealRepository dealRepository;
  private final CompanyRepository companyRepository;
  private final FinancialClassicRepository financialClassicRepo;
  private final FinancialBankingRepository financialBankingRepo;
  private final FinancialInsuranceRepository financialInsuranceRepo;
  private final FinancialRepository financialRepo;
  private final FinancialBankingRepository bankingRepo;
  private final FinancialInsuranceRepository insuranceRepo;
  private final FinancialClassicRepository classicRepo;
  private final DocumentRepository documentRepository;
  private final CompanyMapper companyMapper;
  private final FinancialMapper financialMapper;

  @Override
  @Transactional
  public FinancialDto getFinancialById(Long id) {
    FinancialDto financialDto = financialMapper.financialToFinancialDto(
        financialRepo.findById(id).orElse(null));
    Long companyId = financialRepo.findById(id).orElse(null).getCompany().getId();
    Integer year = financialRepo.findById(id).orElse(null).getYear();
    List<Long> listNext = financialRepo.findNextFinancial(companyId, year);
    List<Long> listPrevious = financialRepo.findPreviousFinancial(companyId, year);
    if (listNext != null && listNext.size() > 0) {
      financialDto.setNextFinancialId(listNext.get(0));
    } else {
      financialDto.setNextFinancialId(id);
    }
    if (listPrevious != null && listPrevious.size() > 0) {
      financialDto.setPreviousFinancialId(listPrevious.get(0));
    } else {
      financialDto.setPreviousFinancialId(id);
    }
    return financialDto;
  }

  @Override
  @Transactional
  public List<FinancialAnalysisResultDto> getFinancialAnalysis(FinancialAnalysis financial) {

    List<FinancialAnalysisResultDto> result = new ArrayList<>();
    List<String> companies = new ArrayList<>();
    for (String sector : financial.getFinancialSector()) {
      if (sector.equalsIgnoreCase("classic")) {
        getFinancialClassicAnalysisResult(financial, companies, result);
      } else if (sector.equalsIgnoreCase("banking")) {
        getFinancialBankingAnalysisResult(financial, companies, result);
      } else if (sector.equalsIgnoreCase("insurance")) {
        getFinancialInsuranceAnalysisResult(financial, companies, result);
      }
    }
    return result;
  }

  public void getFinancialInsuranceAnalysisResult(FinancialAnalysis financial, List<String> companies,
      List<FinancialAnalysisResultDto> result) {
    List<FinancialInsurance> insurance = insuranceRepo.findFinancialInsuranceCustom(
        financial.getSectors(),
        financial.getCountries(), financial.getCompanies(), financial.getFunds(),
        financial.getYears(),
        financial.getQuarter());
    for (FinancialInsurance financialInsurance : insurance) {
      if (companies.contains(financialInsurance.getCompany().getName())) {
        for (FinancialAnalysisResultDto financials : result) {
          if (financials.getCompany().getName()
              .equals(financialInsurance.getCompany().getName())) {
            financials.getInsurance()
                .add(financialMapper.financialInsuranceToFinancialInsuranceDto(
                    financialInsurance));
          }
        }
      } else {
        FinancialAnalysisResultDto analysis = new FinancialAnalysisResultDto();
        companies.add(financialInsurance.getCompany().getName());
        analysis.setCompany(
            companyMapper.companyToCompanyNameDto(financialInsurance.getCompany()));
        analysis.getInsurance()
            .add(financialMapper.financialInsuranceToFinancialInsuranceDto(financialInsurance));
        result.add(analysis);
      }
    }
  }

  public void getFinancialBankingAnalysisResult(FinancialAnalysis financial, List<String> companies,
      List<FinancialAnalysisResultDto> result) {
    List<FinancialBanking> banking = bankingRepo.findFinancialBankingCustom(
        financial.getSectors(),
        financial.getCountries(), financial.getCompanies(), financial.getFunds(),
        financial.getYears(),
        financial.getQuarter());
    for (FinancialBanking financialbanking : banking) {
      if (companies.contains(financialbanking.getCompany().getName())) {
        for (FinancialAnalysisResultDto financials : result) {
          if (financials.getCompany().getName()
              .equals(financialbanking.getCompany().getName())) {
            financials.getBanking()
                .add(financialMapper.financialBankingToFinancialBankingDto(financialbanking));
          }
        }
      } else {
        FinancialAnalysisResultDto analysis = new FinancialAnalysisResultDto();
        companies.add(financialbanking.getCompany().getName());
        analysis.setCompany(
            companyMapper.companyToCompanyNameDto(financialbanking.getCompany()));
        analysis.getBanking().add(
            financialMapper.financialBankingToFinancialBankingDto(financialbanking));
        result.add(analysis);
      }
    }
  }

  public void getFinancialClassicAnalysisResult(FinancialAnalysis financial, List<String> companies,
      List<FinancialAnalysisResultDto> result) {
    List<FinancialClassic> classic = classicRepo.findFinancialClassicCustom(
        financial.getSectors(),
        financial.getCountries(), financial.getCompanies(), financial.getFunds(),
        financial.getYears(),
        financial.getQuarter());
    for (FinancialClassic financialClassic : classic) {
      if (companies.contains(financialClassic.getCompany().getName())) {
        for (FinancialAnalysisResultDto financials : result) {
          if (financials.getCompany().getName()
              .equals(financialClassic.getCompany().getName())) {
            financials.getClassic()
                .add(financialMapper.financialClassicToFinancialClassicDto(financialClassic));
          }
        }
      } else {
        FinancialAnalysisResultDto analysis = new FinancialAnalysisResultDto();
        companies.add(financialClassic.getCompany().getName());
        analysis.setCompany(
            companyMapper.companyToCompanyNameDto(financialClassic.getCompany()));
        analysis.getClassic().add(
            financialMapper.financialClassicToFinancialClassicDto(financialClassic));
        result.add(analysis);
      }
    }
  }


  public FinancialDto saveFinancial(Company company, FinancialDto financialDto) {
    FinancialDto result = new FinancialDto();
    if (company != null) {
      if (financialDto.getFinancialSector().getValue().equalsIgnoreCase("classic")) {
        result = saveFinancialClassic(company, financialDto);
      } else if (financialDto.getFinancialSector().getValue().equalsIgnoreCase("banking")) {
        result = saveFinancialBanking(company, financialDto);
      } else if (financialDto.getFinancialSector().getValue().equalsIgnoreCase("insurance")) {
        result = saveFinancialInsurance(company, financialDto);
      }
      companyRepository.save(company);
      Integer year = financialRepo.findById(result.getId()).orElse(null).getYear();
      List<Long> listNext = financialRepo.findNextFinancial(company.getId(), year);
      List<Long> listPrevious = financialRepo.findPreviousFinancial(company.getId(), year);
      if (listNext != null && listNext.size() > 0) {
        result.setNextFinancialId(listNext.get(0));
      } else {
        result.setNextFinancialId(financialDto.getId());
      }
      if (listPrevious != null && listPrevious.size() > 0) {
        result.setPreviousFinancialId(listPrevious.get(0));
      } else {
        result.setPreviousFinancialId(financialDto.getId());
      }

    }
    return result;
  }

  public FinancialDto saveFinancialClassic(Company company, FinancialDto financialDto) {
    FinancialDto result;
    FinancialClassicDto dtoFinancial = (FinancialClassicDto) financialDto;
    FinancialClassic financial = financialMapper.financialClassicDtoToFinancialClassic(
        dtoFinancial);
    if (financial.getId() != null) {
      Financial financialDom = financialRepo.findById(financial.getId()).orElse(null);
      financial.setCreationDate(financialDom.getCreationDate());
      if (financialDom instanceof FinancialBanking
          || financialDom instanceof FinancialInsurance) {
        financialDom.setCompany(null);
        financialDom.setDocuments(null);
        company.getFinancials().remove(financialDom);
        financial = financialClassicRepo.save(financial);
        System.out.println("banking or Insurance!!");
        company.getFinancials().add(financial);
        result = financialMapper.financialClassicToFinancialClassicDto(financial);
      } else {
        financial = financialClassicRepo.save(financial);
        System.out.println("else banking!!");
        result = financialMapper.financialClassicToFinancialClassicDto(financial);
      }
    } else {
      financial.setCreationDate(new Date());
      financial.setCompany(company);

      financial = financialClassicRepo.save(financial);
      System.out.println("getId null!!");

      company.getFinancials().add(financial);
      result = financialMapper.financialClassicToFinancialClassicDto(financial);
    }
    /** **/
    financial.getDocuments().clear();
    if (financialDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<Document>();
      Document document;
      for (DocumentDto documentDto : financialDto.getDocuments()) {
        document = documentRepository.findById(documentDto.getId()).orElse(null);
        documents.add(document);
      }
      financial.getDocuments().addAll(documents);
      financial = financialClassicRepo.save(financial);
    }
    /** **/
    result = financialMapper.financialClassicToFinancialClassicDto(financial);
    return result;
  }

  public FinancialDto saveFinancialBanking(Company company, FinancialDto financialDto) {
    FinancialDto result;
    FinancialBankingDto dtoFinancial = (FinancialBankingDto) financialDto;
    FinancialBanking financial = financialMapper.financialBankingDtoToFinancialBanking(
        dtoFinancial);
    if (financial.getId() != null) {
      Financial financialDom = financialRepo.findById(financial.getId()).orElse(null);
      financial.setCreationDate(financialDom.getCreationDate());
      if (financialDom instanceof FinancialClassic
          || financialDom instanceof FinancialInsurance) {
        financialDom.setCompany(null);
        financialDom.setDocuments(null);
        company.getFinancials().remove(financialDom);
        financial = financialBankingRepo.save(financial);
        company.getFinancials().add(financial);
        result = financialMapper.financialBankingToFinancialBankingDto(financial);
      } else {
        financial = financialBankingRepo.save(financial);
        result = financialMapper.financialBankingToFinancialBankingDto(financial);
      }
    } else {
      financial.setCreationDate(new Date());
      financial.setCompany(company);
      financial = financialBankingRepo.save(financial);
      company.getFinancials().add(financial);
      result = financialMapper.financialBankingToFinancialBankingDto(financial);
    }

    /** **/

    financial.getDocuments().clear();
    if (financialDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<Document>();
      Document document;
      for (DocumentDto documentDto : financialDto.getDocuments()) {
        document = documentRepository.findById(documentDto.getId()).orElse(null);
        documents.add(document);
      }
      financial.getDocuments().addAll(documents);
      financial = financialBankingRepo.save(financial);
    }
    /** **/
    result = financialMapper.financialBankingToFinancialBankingDto(financial);
    return result;
  }

  public FinancialDto saveFinancialInsurance(Company company, FinancialDto financialDto) {
    FinancialDto result;
    FinancialInsuranceDto dtoFinancial = (FinancialInsuranceDto) financialDto;
    FinancialInsurance financial = financialMapper.financialInsuranceDtoToFinancialInsurance(
        dtoFinancial);
    if (financial.getId() != null) {
      Financial financialDom = financialRepo.findById(financial.getId()).orElse(null);
      financial.setCreationDate(financialDom.getCreationDate());
      if (financialDom instanceof FinancialBanking
          || financialDom instanceof FinancialClassic) {
        financialDom.setCompany(null);
        financialDom.setDocuments(null);
        company.getFinancials().remove(financialDom);
        financial = financialInsuranceRepo.save(financial);
        company.getFinancials().add(financial);
        result = financialMapper.financialInsuranceToFinancialInsuranceDto(financial);
      } else {
        financial = financialInsuranceRepo.save(financial);
        result = financialMapper.financialInsuranceToFinancialInsuranceDto(financial);
      }
    } else {
      financial.setCreationDate(new Date());
      financial.setCompany(company);
      financial = financialInsuranceRepo.save(financial);
      company.getFinancials().add(financial);
      result = financialMapper.financialInsuranceToFinancialInsuranceDto(financial);
    }
    financial.getDocuments().clear();
    if (financialDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : financialDto.getDocuments()) {
        document = documentRepository.findById(documentDto.getId()).orElse(null);
        documents.add(document);
      }
      financial.getDocuments().addAll(documents);
      financial = financialInsuranceRepo.save(financial);
    }
    /** **/
    result = financialMapper.financialInsuranceToFinancialInsuranceDto(financial);
    return result;
  }

  @Override
  @Transactional
  public FinancialDto saveFinancials(Long id, FinancialDto financialDto)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(id).orElse(null);
    if (deal != null) {
      Company company = companyRepository.findById(deal.getCompany().getId()).orElse(null);
      if (company != null) {
        return saveFinancial(company, financialDto);
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public FinancialDto saveFinancialsByCompany(Long id, FinancialDto financialDto)
      throws CompanyNotFoundException {
    Company company = companyRepository.findById(id).orElse(null);
    if (company != null) {
      return saveFinancial(company, financialDto);
    } else {
      throw new CompanyNotFoundException();
    }
  }

  @Override
  @Transactional
  public List<FinancialDto> getDealCompanyFinancials(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        List<FinancialDto> result = new ArrayList<>();
        if (deal.getCompany().getFinancials() != null) {
          for (Financial financial : deal.getCompany().getFinancials()) {
            result.add(financialMapper.financialToFinancialDto(financial));
          }
        }
        return result;
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public List<FinancialDto> getCompanyFinancials(Long companyId) throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);

    if (company != null) {
      List<FinancialDto> result = new ArrayList<>();
      if (company.getFinancials() != null) {
        for (Financial financial : company.getFinancials()) {
          result.add(financialMapper.financialToFinancialDto(financial));
        }
      }
      return result;
    } else {
      throw new CompanyNotFoundException();
    }

  }


  @Override
  public void deleteFinancial(Long id) {
    System.out.println("delete financial!!");
    financialRepo.deleteById(id);
  }

}
