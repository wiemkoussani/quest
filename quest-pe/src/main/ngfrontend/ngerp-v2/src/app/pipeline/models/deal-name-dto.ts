import { DealOverview } from './deal-overview';
import { isNil } from 'lodash';

export class DealNameDto {
  id: number;
  companyName: string;
  fundShortName: string;
  dealName: string;
  dealShortName: string;

  convertToDealNameDto(deal: DealOverview) {
    this.id = deal.id;
    this.companyName = deal.company.shortName;
    this.fundShortName = !isNil(deal.fund) ? deal.fund.shortName : '(UnspecifiedFund)';
    this.dealName = `${this.companyName}_${this.fundShortName}`;
    this.dealShortName = `${this.companyName}_${this.fundShortName}`;
  }
}
