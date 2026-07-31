package com.africinvest.erp.service.impl.shareholding;

import com.africinvest.erp.converters.mappers.ShareholdingMapper;
import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.company.Capitalization;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.shareholding.ShareholdingRecord;
import com.africinvest.erp.dto.shareholding.CapTableDTO;
import com.africinvest.erp.dto.shareholding.CapTableInfoDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CapTableRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingEventRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingRecordRepository;
import com.africinvest.erp.service.shareholding.IShareholdingCapTableService;
import com.africinvest.utils.audit.AuditUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShareholdingCapTableServiceImpl implements IShareholdingCapTableService {

  private final CompanyRepository companyRepository;
  private final com.africinvest.erp.repository.company.CapitalizationRepository CapitalizationRepository;
  private final CapTableRepository capTableRepository;
  private final ShareholdingEventRepository shareholdingEventRepository;
  private final ShareholdingRecordRepository shareholdingRecordRepository;
  private final ShareholdingMapper shareholdingMapper;
  private final AuditUtils auditUtils;


  @Override
  public Object getEntityCapTableInfosNames(Long entityId, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException {
    List<Object> capTableInfosNames = new ArrayList<>();
    Company company = companyRepository.findById(entityId).orElse(null);
    if (company.getCapitalization() != null) {
      for (CapTable capTable : getEntityCapTableInfosNamesAtSpecificRevision(
          company.getCapitalization(), revisionId)) {
        CapTableInfoDto result = new CapTableInfoDto();
        result.setId(capTable.getId());
        result.setName(capTable.getName());
        capTableInfosNames.add(result);
      }
    }
    ;
    return capTableInfosNames;
  }

  private List<CapTable> getEntityCapTableInfosNamesAtSpecificRevision(
      Capitalization capitalization, Integer revisionId) {
    if (revisionId == null) {
      return capitalization.getCapTables();
    } else {
      return companyRepository.findCompanyCaptableInfosAtSpecificRevision(capitalization.getId(),
          revisionId);
    }
  }


  @Override
  public CapTableDTO getCapTable(Long entityId, String name)
      throws DealNotFoundException, CompanyNotFoundException {
    CapTableDTO capTableDTO = new CapTableDTO();
    Company company = companyRepository.findById(entityId).orElse(null);
    CapTable capTable = capTableRepository.findByNameAndCompany(name, (Company) company)
        .orElse(null);
    if (capTable != null) {
      capTableDTO = shareholdingMapper.captableToCapTableDto(capTable);
    }
    return capTableDTO;
  }


  @Override
  @Transactional
  public void saveCapTableInfo(Long dealId, CapTableInfoDto addCapTableInfoReq)
      throws DealNotFoundException, CompanyNotFoundException {
    Company company = companyRepository.findById(dealId).orElse(null);
    CapTable capTable = capTableRepository.findByNameAndCompany(addCapTableInfoReq.getName(),
        company).orElse(null);
    if (capTable != null) {
      throw new DealNotFoundException();
    }

    if (company != null) {
      auditUtils.activateDealAudit(company);
      capTable = capTableRepository.findById(addCapTableInfoReq.getId()).orElse(null);
      if (capTable != null) {
        capTable.setName(addCapTableInfoReq.getName());
        capTableRepository.save(capTable);
      } else {
        capTable = new CapTable();
        capTable.setName(addCapTableInfoReq.getName());
        if (company.getCapitalization() == null) {
          Capitalization capitalization = new Capitalization();
          capitalization.setCompany(company);
          company.setCapitalization(capitalization);
          capTable.setCapitalization(capitalization);
          capTableRepository.save(capTable);
          capitalization.getCapTables().add(capTable);
          CapitalizationRepository.save(capitalization);
        } else {
          company.getCapitalization().getCapTables().add(capTable);
          capTable.setCapitalization(company.getCapitalization());
          capTableRepository.save(capTable);
          CapitalizationRepository.save(company.getCapitalization());
        }
        companyRepository.save(company);

      }
    }
  }

  @Override
  @Transactional
  public Object deleteCapTableInfo(Long dealId, String name)
      throws DealNotFoundException, CompanyNotFoundException {
    Company company = companyRepository.findById(dealId).orElse(null);
    CapTable capTable = capTableRepository.findByNameAndCompany(name, company).orElse(null);
    company.getCapitalization().getCapTables().remove(capTable);
    for (ShareholdingEvent shareholdingEvent : capTable.getShareholdingEvents()) {
      for (ShareholdingRecord shareholdingRecord : shareholdingEvent.getShareholdingRecords()) {
        shareholdingRecordRepository.delete(shareholdingRecord);
      }
      shareholdingEventRepository.delete(shareholdingEvent);
    }
    capTable.getShareholdingEvents();
    capTableRepository.delete(capTable);
    return null;
  }
}
