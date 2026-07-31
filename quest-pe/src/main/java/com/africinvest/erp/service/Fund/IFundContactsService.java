package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundContactCheckDto;
import com.africinvest.erp.dto.fund.FundContactsDto;
import com.africinvest.erp.dto.fund.FundContactsParametersDto;

public interface IFundContactsService {

  public FundContactsParametersDto getFundContactsParameters();

  public FundContactsDto saveFundContacts(FundContactsDto fund);

  void createDynamicLinkForFundContacts(
      FundContacts savedfundContacts, FundContactsDto fundContactsDto, Fund fund);

  public FundContactsDto getFundContactsById(Long fundId, Integer revisionNumber);

  public ResultListWrapper<FundContactsDto> getFundContactsPage(int pageNumber);

  public ResultListWrapper<FundContactsDto> getFundContactsByFundId(Long id, Integer revisionId,
      int pageNumber);

  public ResultListWrapper<FundContactsDto> getFundContactsByInvestorId(Long investorId,
      Integer revisionId, int page,
      int itemPerPage);

  public ResultListWrapper<FundContactsDto> getFundContactsByInvestorVehicleId(Long investorVehicleId,
      Integer revisionId, int page,
      int itemPerPage);

  ResultListWrapper<FundContactsDto> getDeletedFundContactsByFundId(Long fundId,
      Integer revisionNumber);

  public void deleteFundContact(long id);

  FundContactsDto saveFundContacts(Long investorId, FundContactsDto contact);

  Boolean checkFundContactExistence(FundContactCheckDto fundContactCheckDto);

}
