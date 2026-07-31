package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import java.util.Date;

public class PortfolioExportParamDto {

  private Date date;

  private int fcy;

  private DealPortfolioFilterDto filter;

  public PortfolioExportParamDto() {
    super();
  }

  public PortfolioExportParamDto(Date date, int fcy, DealPortfolioFilterDto filter) {
    super();
    this.date = date;
    this.fcy = fcy;
    this.filter = filter;
  }

  public Date getDate() {
    return date;
  }

  public void setDate(Date date) {
    this.date = date;
  }

  public int getFcy() {
    return fcy;
  }

  public void setFcy(int fcy) {
    this.fcy = fcy;
  }

  public DealPortfolioFilterDto getFilter() {
    return filter;
  }

  public void setFilter(DealPortfolioFilterDto filter) {
    this.filter = filter;
  }

}
