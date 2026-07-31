export class ValuationDTO {
  id: number;
  calculationDate: number;
  distributed: number;
  dpi: number;
  fairValue: number;
  fund: any;
  grossIrr: number;
  netIrr: number;
  netIrrAfterCarried: number;
  otherAssets: number;
  otherLiabilities: number;
  paidIn: number;
  residualValue: number;
  rvpi: number;
  totalCommitted: number;
  totalValue: number;
  tvpi: number;

  constructor() {}

  public convertToDto(data: any) {
    this.id = data.id;
    this.calculationDate = data.calculationDate;
    this.distributed = data.distributed;
    this.dpi = data.dpi;
    this.fairValue = data.fairValue;
    this.fund = data.fund;
    this.grossIrr = data.grossIrr;
    this.netIrr = data.netIrr;
    this.netIrrAfterCarried = data.netIrrAfterCarried;
    this.otherAssets = data.otherAssets;
    this.otherLiabilities = data.otherLiabilities;
    this.paidIn = data.paidIn;
    this.residualValue = data.residualValue;
    this.rvpi = data.rvpi;
    this.totalCommitted = data.totalCommitted;
    this.totalValue = data.totalValue;
    this.tvpi = data.tvpi;
  }
}
