package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.company.ExitOutlookDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ExitTermDto;
import com.africinvest.erp.dto.deal.ExitTermParameters;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import java.util.List;

public interface IExitOutlookService {

  ExitOutlookDto saveExitOutlook(Long dealId, ExitOutlookDto dto)
      throws DealNotFoundException, CompanyNotFoundException;

  ExitOutlookDto getExitOutlook(Long dealId, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException;

  ExitTermDto saveExitTerm(Long dealId, ExitTermDto dto) throws DealNotFoundException;

  ExitTermDto getExitTerm(Long dealId) throws DealNotFoundException;

  List<ParameterDto> getExitTypes();

  ExitTermParameters getExitTermParameters();
}
