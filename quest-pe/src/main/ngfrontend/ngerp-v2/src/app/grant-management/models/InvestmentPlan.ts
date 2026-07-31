import { ApprovedInvestmentPlan } from './ApprovedInvestmentPlan';

export class InvestmentPlan {
  land: ApprovedInvestmentPlan;
  civilEngineeringExpenditure: ApprovedInvestmentPlan;
  furnishingExpenditure: ApprovedInvestmentPlan;
  importedEquipment: ApprovedInvestmentPlan;
  localEquipment: ApprovedInvestmentPlan;
  transportationEquipment: ApprovedInvestmentPlan;
  approachAndMiscellaneousExpenses: ApprovedInvestmentPlan;
  workingCapital: ApprovedInvestmentPlan;
}

export const translationInvestmentPlan = [
  {
    key: 'land',
    labels: {
      label_eng: 'Land',
      label_fr: 'Terrain',
    },
  },
  {
    key: 'civilEngineeringExpenditure',
    labels: {
      label_eng: 'Civil Engineering Expenditure',
      label_fr: 'Génie civil',
    },
  },
  {
    key: 'furnishingExpenditure',
    labels: {
      label_eng: 'Furnishing Expenditure',
      label_fr: 'Aménagement',
    },
  },
  {
    key: 'importedEquipment',
    labels: {
      label_eng: 'Imported Equipment',
      label_fr: 'Équipement importé',
    },
  },
  {
    key: 'localEquipment',
    labels: {
      label_eng: 'Local Equipment',
      label_fr: 'Équipement local',
    },
  },
  {
    key: 'transportationEquipment',
    labels: {
      label_eng: 'Transportation Equipment',
      label_fr: 'Matériel transport',
    },
  },
  {
    key: 'approachAndMiscellaneousExpenses',
    labels: {
      label_eng: 'Approach And Miscellaneous Expenses',
      label_fr: 'F. approche & divers',
    },
  },
  {
    key: 'workingCapital',
    labels: {
      label_eng: 'Working Capital',
      label_fr: 'Fonds de roulement',
    },
  },
];
