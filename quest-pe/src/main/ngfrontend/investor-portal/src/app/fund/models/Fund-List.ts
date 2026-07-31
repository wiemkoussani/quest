import { MultipleFormatPipe, RateFormatPipe } from 'utils-lib';
import { NumberFormatPipe } from '../../shared/pipes/number-format.pipe';

export class FundList {
  np = new NumberFormatPipe();
  rfp = new RateFormatPipe();
  mfp = new MultipleFormatPipe();
  id?: number;
  FundShortName?: string;
  name?: string;
  FundStatus?: string;
  FundCommitment?: any;
  PaidIn?: any;
  Distributed?: any;
  ResidualValue?: any;
  DPI?: any;
  RVPI?: any;
  TVPI?: any;
  NetIRR?: any;
  InvestedCapital?: any;
  RealizedValue?: any;
  UnrealizedValue?: any;
  TotalValue?: any;
  GrossMOIC?: any;
  GrossIRR?: any;
  Currency?: string;
  year?: number;

  convertFundDTO(entity): FundList {
    let fund: FundList = new FundList();
    fund.id = entity.id;
    fund.FundShortName = entity.name;
    fund.Currency = entity.currency;
    fund.year = entity.year;

    fund.FundCommitment = this.np.transform(entity.totalCommitment);
    fund.PaidIn = this.np.transform(entity.fundPerformance.paidIn);
    fund.Distributed = this.np.transform(entity.fundPerformance.distributed);
    fund.ResidualValue = this.np.transform(entity.fundPerformance.residualValue);
    fund.DPI = this.mfp.transform(entity.fundPerformance.dpi);
    fund.RVPI = this.mfp.transform(entity.fundPerformance.rvpi);
    fund.TVPI = this.mfp.transform(entity.fundPerformance.tvpi);
    fund.NetIRR = this.rfp.transform(entity.netIrr);
    fund.InvestedCapital = this.np.transform(entity.investedCapital);
    fund.RealizedValue = this.np.transform(entity.realizedValue);
    fund.UnrealizedValue = this.np.transform(entity.unrealizedValue);
    fund.TotalValue = this.np.transform(entity.totalValue);
    fund.GrossMOIC = this.mfp.transform(entity.grossMoic);
    fund.GrossIRR = this.rfp.transform(entity.grossIrr);
    return fund;
  }
  constructor() {}
}
