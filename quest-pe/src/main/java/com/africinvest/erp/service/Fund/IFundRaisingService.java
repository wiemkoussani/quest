package com.africinvest.erp.service.Fund;

import com.africinvest.erp.agentic.model.fundRaising.FundRaisingModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.ActionParametersDto;
import com.africinvest.erp.dto.fundRaising.*;
import java.util.List;
import org.springframework.data.domain.PageRequest;

public interface IFundRaisingService {


  List<FundRaisingModelDTO> getFundRaisingForModel(Long fundId);

  public ResultListWrapper<FundRaisingDto> getFundRaisingByFundId(Long id, int pageNumber);

  public FundRaisingParametersDto getFundRaisingParameters();

  public FundRaisingDto saveFundRaising(FundRaisingDto fund);

  public FundRaisingDto getFundRaisingById(Long fundRaisingId, Integer revisionNumber);

  public ResultListWrapper<FundRaisingGridDto> getFundRaisingPage(int pageNumber, int itemPerPage,
      String sortParam);

  List<String> getAllFundRaisingNamesForModel();

  public List<FundRaisingInvestorDto> getFundRaisings(Long investorId);

  public List<FundRaisingInvestorDto> getVehicleFundRaisings(Long investorVehicleId);


  public ActionParametersDto getActionParameters();

  public EventParametersDto getEventParameters();


  public Long getExistingFundRaisingByFundIdandInvestorId(Long fundId, Long investorId);

  public Long getExistingFundRaisingByFundIdandInvestorIdAndInvestorVehicleId(Long fundId, Long investorId, Long investorVehicleId);

  public void deleteFundRaising(Long id);


  public ResultListWrapper<FundRaisingDto> getInvestorFundRaisingOpportunities(Long investorId,
      int pageNumber,
      int itemPerPage);

  public FundRaisingDto getFundRaisingDetails(Long fundRaisingId);


  ResultListWrapper<FundRaisingGridDto> getFundRaisingPage(FundRaisingFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig, Integer revisionId);

  List<FundRaisingModelDTO> getFundRaisingPageModel(Long id) ;

  /**
   * Build the FundRaisingFilterDto from name/value filter parameters.
   * Name resolution (name → ID) is handled downstream by FundRaisingSpecificationProvider.
   */
  FundRaisingFilterDto buildFundRaisingFilter(
      List<String> fundNames,
      List<String> statusValues,
      List<String> temperatureValues,
      List<String> investorNames,
      List<String> vehicleNames);

  /**
   * Build the FundRaisingActivityFilterDto from filter parameters
   */
  FundRaisingActivityFilterDto buildFundRaisingActivityFilter(
      List<Long> fundIds,
      List<Long> investorIds);

  /**
   * Format date to readable date string
   */
  String formatDate(java.util.Date date);

  /**
   * Format timestamp to readable date string
   */
  String formatTimestamp(Long timestamp);
}
