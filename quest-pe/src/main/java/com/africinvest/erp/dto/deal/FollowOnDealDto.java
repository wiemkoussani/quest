package com.africinvest.erp.dto.deal;

import com.africinvest.erp.enumerations.DealStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FollowOnDealDto {

  private String comments;

  private DealStatusEnum dealStatus;

  private String descriptionApprovedTransaction;

  private Double eqFcy;

  private Double ebitda;

  private Double eqLcy;

  private Long id;

  private Boolean icApproval;

  private Long icApprovalDate;

  private String loanAgr;

  private Double multipleEbitda;

  private boolean onHold;

  private Double priceEarning;

  private Double priceToBook;

  private Double quasiEqLcy;

  private Double quasiEqFcy;

  private String shareholdersAgr;

  private Double turnover;

}
