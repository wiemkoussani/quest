package com.africinvest.erp.service.financialInstrument;

import com.africinvest.erp.agentic.model.deal.InstrumentModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financialInstrument.InstrumentDetailsDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import java.util.List;

import org.springframework.data.domain.PageRequest;

public interface IInstrumentInfoService {


  ResultListWrapper<InstrumentInfoDto> getInstrumentInfoPage(Long companyId, SpecificationConfig specificationConfig, PageRequest page);

  InstrumentInfoDto saveInstrumentInfo(InstrumentInfoDto instrumentInfoDto);

  void deleteInstrumentInfo(Long instrumentInfoId);

  List<InstrumentInfoDto> getInstrumentInfoList(Long companyId, SpecificationConfig specificationConfig);
  List<InstrumentModelDTO> getInstrumentInfoModelList(Long companyId, SpecificationConfig specificationConfig) ;

  List<InstrumentDetailsDto> getInstrumentsByCompanyID(Long companyID);
}
