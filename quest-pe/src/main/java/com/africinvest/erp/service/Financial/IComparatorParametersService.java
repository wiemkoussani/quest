package com.africinvest.erp.service.Financial;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.comparator.ComparatorParametersDto;
import com.africinvest.erp.dto.comparator.PortalComparatorConfigurationNameDto;
import com.africinvest.erp.dto.comparator.PortalComparatorParameterDto;
import com.africinvest.erp.dto.financial.FinancialPortfilioParameters;
import com.africinvest.erp.exception.ResultNotFoundException;
import java.util.List;

public interface IComparatorParametersService {

  public ComparatorParametersDto saveComparatorParameters(
      ComparatorParametersDto financialPortfilioParameters);

  public ComparatorParametersDto findComparatorParametersById(Long id)
      throws ResultNotFoundException;

  public ResultListWrapper<ComparatorParametersDto> findAllComparatorParameters(int pageNumber,
      int itemPerPage);

  public PortalComparatorParameterDto saveComparatorParameters(
      PortalComparatorParameterDto comparatorConfiguration);

  public List<PortalComparatorConfigurationNameDto> getAllFinancialConfigs();

  public List<PortalComparatorConfigurationNameDto> getAllPortalFinancialConfigs();

  public List<PortalComparatorConfigurationNameDto> getAllImpactDataConfigs();

  public List<PortalComparatorConfigurationNameDto> getAllPortalImpactDataConfigs();

  public PortalComparatorParameterDto findComparatorConfigurationById(Long configId)
      throws ResultNotFoundException;

  public FinancialPortfilioParameters getFinancialComparatorParameters();

  public FinancialPortfilioParameters getPortalFinancialComparatorParameters();

  public PortalComparatorParameterDto savePortalComparatorParameters(
      PortalComparatorParameterDto comparatorConfiguration);
}
