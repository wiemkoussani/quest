package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.shareholding.ShareholderDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyShareholdersDto {

  private ShareholderDto shareholder;

  private List<Long> shareholdersToDelete = new ArrayList<Long>();
}
