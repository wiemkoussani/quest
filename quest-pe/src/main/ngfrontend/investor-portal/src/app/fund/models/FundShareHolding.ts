import { DatePipe } from '@angular/common';
import { NumberFormatPipe } from '../../shared/pipes/number-format.pipe';

export class FundShareHolding {
  datePipe = new DatePipe('en-FR');
  np = new NumberFormatPipe();
  InvestorName: string;
  Date: any;
  ClosingType: string;
  TotalCommitment: any;
  CommitmentPercent: any;
  PaidIn: any;
  Distributed: any;
  ResidualValue: any;
  DPI: any;
  RVPI: any;
  TVPI: any;

  constructor() {}

  convertShareholdingDTO(entity): FundShareHolding {
    let sh: FundShareHolding = new FundShareHolding();
    sh.InvestorName = entity.investor?.shortName;
    sh.Date = this.datePipe.transform(entity.closingDate, 'dd/MM/yy');
    sh.ClosingType = entity.closingType.value;
    sh.TotalCommitment = this.np.transform(entity.commitment);
    sh.CommitmentPercent = `${this.np.transform(entity.stats.commitmentPortion)}%`;
    sh.PaidIn = this.np.transform(entity.stats.paidIn);
    sh.Distributed = this.np.transform(entity.stats.distributed);
    sh.ResidualValue = this.np.transform(entity.stats.residualValue);
    sh.DPI = this.np.transform(entity.stats.dpi);
    sh.RVPI = this.np.transform(entity.stats.rvpi);
    sh.TVPI = this.np.transform(entity.stats.tvpi);
    return sh;
  }
}
