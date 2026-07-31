package com.africinvest.erp.service.impl.shareholding;

import static com.africinvest.erp.enumerations.AfricinvestEntityEnumType.COMPANY;

import com.africinvest.erp.domain.shareholding.ShareholdingEntity;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.service.Company.ICompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@RequiredArgsConstructor
public class ShareholdingUtilsService {

  private final SPVRepository spvRepository;
  private final CompanyRepository companyRepository;
  private final ICompanyService companyService;

  public ShareholdingEntity getEntity(Long entityId, Integer revisionId,
      AfricinvestEntityEnumType entityType) throws DealNotFoundException, CompanyNotFoundException {
    ShareholdingEntity result = null;
    if (revisionId == null || revisionId == 0) {
      if (entityType == COMPANY) {
        result = companyRepository.findById(entityId).orElse(null);
      } else if (entityType == AfricinvestEntityEnumType.SPV) {
        result = spvRepository.findById(entityId).orElse(null);
      }
    } else {
      if (entityType == COMPANY) {
        result = companyService.findCompanyByEntityIdAndRevisionId(false, entityId, revisionId);
      } else if (entityType == AfricinvestEntityEnumType.SPV) {
        result = spvRepository.findRevision(entityId, revisionId).get().getEntity();
      }
    }

    return result;
  }

}
