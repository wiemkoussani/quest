export class SubFund {
  id: number;
  releaseYear: number;
  releasedAmount: number;
  reimbursedAmount: number;
  usageEndDate: Date;
  repaymentStartDate: Date;
  active: boolean;

  regulatoryMinEmploymentRatio: number;
  regulatoryMinEmploymentAmount: number;
  regulatoryEffectiveEmploymentAmount: number;
  regulatoryEffectiveEmploymentRatio: number;
  regulatoryRemainingToInvestAmount: number;

  fiscalMinEmploymentRatio: number;
  fiscalMinEmploymentAmount: number;
  fiscalEffectiveEmploymentAmount: number;
  fiscalEffectiveEmploymentRatio: number;
  fiscalRemainingToInvestAmount: number;

  offCatalogMaxEmploymentRatio: number;
  offCatalogMaxEmploymentAmount: number;
  offCatalogEffectiveEmploymentAmount: number;
  offCatalogEffectiveEmploymentRatio: number;
  offCatalogRemainingAvailableAmount: number;

  freeMaxEmploymentRatio: number;
  freeMaxEmploymentAmount: number;
  freeEffectiveEmploymentAmount: number;
  freeEffectiveEmploymentRatio: number;
  freeRemainingAvailableAmount: number;

  ocaMaxEmploymentRatio: number;
  ocaMaxEmploymentAmount: number;
  ocaEffectiveEmploymentAmount: number;
  ocaEffectiveEmploymentRatio: number;
  ocaRemainingAvailableAmount: number;

  ocaCatalogMaxEmploymentRatio: number;
  ocaCatalogMaxEmploymentAmount: number;
  ocaCatalogEffectiveEmploymentAmount: number;
  ocaCatalogEffectiveEmploymentRatio: number;
  ocaCatalogRemainingAvailableAmount: number;

  fund: any;
}
