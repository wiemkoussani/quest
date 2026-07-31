package com.africinvest.erp.service.Investor;

import com.africinvest.erp.agentic.model.investor.InvestorVehicleModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.dto.investor.InvestorVehicleFilterDto;
import com.africinvest.erp.dto.investor.InvestorVehicleGridDto;
import javassist.NotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IInvestorVehicleService {
  @Transactional
  InvestorVehicleDto getVehicleById(Long vehicleId, Integer revNumber) throws NotFoundException;

  ResultListWrapper<InvestorVehicleGridDto> getInvestorVehiclesPage(InvestorVehicleFilterDto filter, PageRequest page,
                                                                    SpecificationConfig specificationConfig);

  InvestorVehicleDto saveVehicle(InvestorVehicleDto vehicle);

  void deleteVehicle(Long vehicleId);

  ResultListWrapper<InvestorVehicleDto> getDeletedVehicles(Long id, int page, int itemPerPage);

  ResultListWrapper<InvestorVehicleDto> getVehicleByInvestorId(Long investorId, Integer revisionId,
                                                               int page, int itemPerPage);

  List<InvestorVehicleModelDTO> getVehicleByInvestorIdModel(Long investorId) ;

  List<DocumentDto> saveDocuments(Long investorId, List<DocumentDto> doc);

  Boolean checkNameAndParentInvestorExistence(String name, Long parentInvestorId);
}
