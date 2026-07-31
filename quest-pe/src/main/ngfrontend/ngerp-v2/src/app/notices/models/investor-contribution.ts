export class investorContribution {
  label: string;
  totalAmount: number;
  shareInEuro: number;
  sharePercentage: number;
  remark: string;
  subContributions: investorContribution[];

  constructor() {
    this.totalAmount = 0;
    this.shareInEuro = 0;
    this.sharePercentage = 0;
    this.subContributions = [];
  }
}
