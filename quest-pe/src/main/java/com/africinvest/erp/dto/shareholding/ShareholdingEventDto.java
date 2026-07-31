package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.enumerations.ShareholdingEventTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingEventDto {

  private Long id;

  private List<ShareholdingRecordDto> shareholdingRecords;

  private Date date;

  private ShareholdingEventTypeEnum eventType;

  private ShareholderDto2 from;

  private ShareholderDto2 to;

  private Double amount;

  private Double capitalStock;

  private Double totalShares;

  private Double totalSharesPercentage;

  private String label;

  private String description;

  private Double newShareIssued;

  private Double preTotalShares;

  private Double preSharePrice;

  private Double preInvestmentValuation;

  private Double postTotalShares;

  private Double postSharePrice;

  private Double postInvestmentValuation;

  private ShareholdingEventHeaderDto header;

  public ShareholdingEventDto() {
    this.shareholdingRecords = new ArrayList<>();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof ShareholdingEventDto)) {
      return false;
    }
    ShareholdingEventDto that = (ShareholdingEventDto) o;
    return Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }
}
