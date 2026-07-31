import { WindowConfig } from 'window-lib';

export const COMPANY_DEALS_FILTER_FIELDS: string[] = [
  'companyShortName',
  'dealStatus',
  'subStatus.value',
  'investmentEntities.firstInvestment.investmentEntity.name',
  'investmentEntities.firstInvestment.investmentSize',
  'currency.name',
  'office.officeName',
  'country.name',
  'sourceName',
  'identifiedDate',
];

export const DIBURSEMENT_CONFIG: WindowConfig = {
  width: 350,
};
