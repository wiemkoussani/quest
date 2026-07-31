package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.domain.shareholding.Shareholding;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingDto {

  private Long companyId;

  private Long shareholderId;

  private Shareholding shareholding;

  public ShareholdingDto(Shareholding shareholding) {
    this.companyId = shareholding.getCompany().getId();
    this.shareholderId = shareholding.getShareholder().getId();
  }

  public ShareholdingDto(Long companyId, Long shareholderId) {
    this.companyId = companyId;
    this.shareholderId = shareholderId;
  }

  public ShareholdingDto(Long companyId, Long shareholderId, Shareholding shareholding) {
    this.companyId = companyId;
    this.shareholderId = shareholderId;
    this.shareholding = shareholding;
  }

  @Override
  public int hashCode() {
    return this.companyId.intValue();
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof ShareholdingDto shareholding) {
      // if (shareholding.getCompanyId().equals(this.companyId)
      // && shareholding.getShareholderId().equals(this.shareholderId))
      if (shareholding.getCompanyId().equals(this.companyId)) {
        if (shareholding.getShareholderId() == null) {
          isEqual = this.shareholderId == null;
        }
      }
      // isEqual = true;
    }
    return isEqual;
  }

}
