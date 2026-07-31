package com.africinvest.erp.service.spv;

import com.africinvest.erp.dto.shareholding.ShareholderDto;

import java.util.List;

public interface ISPVShareholdersService {


  public ShareholderDto saveSpvShareholding(Long spvId, ShareholderDto shareholderDto,
                                            List<Long> ids);

  public List<ShareholderDto> getSpvShareholders(Long id);
}
