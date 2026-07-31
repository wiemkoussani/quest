import { DecisionFinancialPlan } from './DecisionFinancialPlan';

export class FinancialPlan {
  socialCapital: DecisionFinancialPlan;
  equityCapital: DecisionFinancialPlan;
  associatedCurrentAccounts: DecisionFinancialPlan;
  termCredit: DecisionFinancialPlan;
  shortTermCredit: DecisionFinancialPlan;
  mediumTermCredit: DecisionFinancialPlan;
  leasingCredit: DecisionFinancialPlan;
  foreignCredit: DecisionFinancialPlan;
  otherCredit: DecisionFinancialPlan;
  endowment: DecisionFinancialPlan;
  donation: DecisionFinancialPlan;
  capitalIncrease: DecisionFinancialPlan;
  localSupplierCredit: DecisionFinancialPlan;
  foreignSupplierCredit: DecisionFinancialPlan;
}

export const translationFinancialPlan = [
  {
    key: 'socialCapital',
    labels: {
      label_eng: 'Social Capital',
      label_fr: 'capital social',
    },
  },
  {
    key: 'equityCapital',
    labels: {
      label_eng: 'Equity Capital',
      label_fr: 'Fonds propres',
    },
  },
  {
    key: 'associatedCurrentAccounts',
    labels: {
      label_eng: 'Associated Current Accounts',
      label_fr: 'Cpt courant associés',
    },
  },
  {
    key: 'termCredit',
    labels: {
      label_eng: 'Term Credit',
      label_fr: 'Crédit à terme',
    },
  },
  {
    key: 'shortTermCredit',
    labels: {
      label_eng: 'Short Term Credit',
      label_fr: 'Crédit court terme',
    },
  },
  {
    key: 'mediumTermCredit',
    labels: {
      label_eng: 'Medium Term Credit',
      label_fr: 'Crédit moyen Terme',
    },
  },
  {
    key: 'leasingCredit',
    labels: {
      label_eng: 'Leasing Credit',
      label_fr: 'Crédit leasing',
    },
  },
  {
    key: 'foreignCredit',
    labels: {
      label_eng: 'Foreign Credit',
      label_fr: 'Crédit étranger',
    },
  },
  {
    key: 'otherCredit',
    labels: {
      label_eng: 'Other Credit',
      label_fr: 'Autre Crédit',
    },
  },
  {
    key: 'endowment',
    labels: {
      label_eng: 'Endowment',
      label_fr: 'Dotation',
    },
  },
  {
    key: 'donation',
    labels: {
      label_eng: 'Donation',
      label_fr: 'Don',
    },
  },

  {
    key: 'capitalIncrease',
    labels: {
      label_eng: 'Capital Increase',
      label_fr: 'Augmentation capital',
    },
  },
  {
    key: 'localSupplierCredit',
    labels: {
      label_eng: 'Local Supplier Credit',
      label_fr: 'C. fournisseur loc.',
    },
  },
  {
    key: 'foreignSupplierCredit',
    labels: {
      label_eng: 'Foreign Supplier Credit',
      label_fr: 'C. fournisseur etr.',
    },
  },
];
