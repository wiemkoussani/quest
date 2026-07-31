export const DEAL_TEMPLATES = [
  'Overall Metrics',
  'Sectors Distribution',
  'Countries Distribution',
  'Operation Type Distribution',
  'Sectors Distribution Per Year',
  'Countries Distribution Per Year',
  'Operation Type Distribution Per Year',
  'Irr and Cost Multiple Per Sector',
  'Irr and Cost Multiple Per Country',
  'Country Stats',
  'Company Distribution Per Sector',
  'Company Distribution Per Country',
  'Deal Distribution Per Sector',
  'Deal Distribution Per Country',
  'Deals Per Status Distribution',
];
export const FUND_RAISING_TEMPLATES = [
  'Funds Distribution',
  'Fund Status Distribution',
  'Investors Distribution',
  'Investor Status Distribution',
  'Funds Ownership By Investor Type',
  'Funds Per Status Distribution',
  'FundRaisings Per Status Distribution',
  'Fund Commitments By Investor',
  'Top Investors',
];
export const INVESTOR_TEMPLATES = [
  'Investor Cashflows Distribution',
  'Investors Per Status Distribution',
  'Investor Commitments By Fund',
];
export const INVESTEMENT_TEMPLATES = ['Investment Cashflows Distribution'];
export const ESG_TEMPLATES = ['ESG Action Plans'];
export const VARIOUS_TEMPLATES = [
  ...DEAL_TEMPLATES,
  ...ESG_TEMPLATES,
  ...FUND_RAISING_TEMPLATES,
  ...INVESTEMENT_TEMPLATES,
  ...INVESTOR_TEMPLATES,
];
