package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.fundRaising.FundRaisingFilterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingSnapshotDto;

import java.util.LinkedHashMap;
import java.util.List;

public interface IFundRaisingSnapshotService {
  public LinkedHashMap<String, List<FundRaisingSnapshotDto>> getFundRaisingSnapshots(int pageNumber,
                                                                                     int itemPerPage);

  public List<FundRaisingSnapshotDto> getFundRaisingStatusSnapshots(int page, int itemPerPage,
                                                                    Long parameterId);

  public LinkedHashMap<String, List<FundRaisingSnapshotDto>> getFilteredFundRaisingSnapshots(
      FundRaisingFilterDto filter, int page, int itemsPerPage);

  List<FundRaisingSnapshotDto> getFundRaisingStatusFilteredSnapshots(
      FundRaisingFilterDto filter, int page,
      int itemPerPage, Long parameterId);
}
