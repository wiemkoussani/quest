import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';

export const CHECKLISTS_CONFIG: WindowConfig = {
  width: 700,
  title: 'CHECKLISTS',
};

export const GOVERNANCE_MEETINGS_CONFIG: WindowConfig = {
  width: 450,
};
export const COMPANY_DEAL_DIALOG_CONFIG: WindowConfig = {
  width: 650,
};

export const COMPANY_DEAL_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(60),
};
export const COMPANY_DEAL_CONFIG_WIDER: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
};
export const CATEGORY_DEAL_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(60, 1000, 1800),
};
export const Question_DEAL_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(60, 1000, 1800),
};
export const Answer_DEAL_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(60, 1000, 1800),
};

export const AFFILIATE_CONFIG: WindowConfig = {
  width: 550,
};

export const MONDATORY_FIELDS_CONFIG: WindowConfig = {
  width: 750,
  title: 'Filling Mandatory Fields',
};

export const REASON_OF_REJECTION_CONFIG: WindowConfig = {
  width: 500,
};

export const DIBURSEMENT_CONFIG: WindowConfig = {
  width: 350,
};

export const OVERVIEW_INDICATORS_CONFIG: WindowConfig = {
  width: 750,
  title: 'Overview Indicators',
};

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

export const GOVERNANCE_MEETING_FILTER_FIELDS: string[] = ['meetingDate', 'type.value', 'subject'];

export class TableConfig {
  public static getPlannifiedProcessTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Process Instance', 'processInstance', 'processInstance'),
      new TableColumn('State', 'state', 'state'),
      new TableColumn('Deal Source', 'dealSource', 'deamSource'),
      new TableColumn('Deal Destination', 'dealDestination', 'dealDestination'),
      new TableColumn('Start', 'start', 'start'),
      new TableColumn('View', 'view', 'view'),
    ];

    return [...tableColumns];
  };

  public static getPlannifiedFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('processInstance', 'processInstance');
    fieldMapping.set('state', 'state');
    fieldMapping.set('dealSource', 'nadealSourceme');
    fieldMapping.set('dealDestination', 'dealDestination');
    fieldMapping.set('start', 'start');
    fieldMapping.set('view', 'view');

    return fieldMapping;
  }

  public static getExtraProcessTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Process Instance', 'processInstance', 'processInstance'),
      new TableColumn('State', 'state', 'state'),
      new TableColumn('Start', 'start', 'start'),
      new TableColumn('View', 'view', 'view'),
    ];

    return [...tableColumns];
  };

  public static getExtraFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('processInstance', 'processInstance');
    fieldMapping.set('state', 'state');
    fieldMapping.set('start', 'start');
    fieldMapping.set('view', 'view');

    return fieldMapping;
  }
  public static getTaskOpportunityHistoryFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    return fieldMapping;
  }
  public static getTaskOpportunityHistoryColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Date de Réception', '', 'receptionDate', null, null, null, null, false, false),
      new TableColumn('Sicar', '', 'sicarShortName', null, null, null, null, false, false),
      new TableColumn("Nom de l'entreprise", '', 'companyOpportunityShortName', null, null, null, null, false, false),
      new TableColumn('RNE', '', 'rne', null, null, null, null, false, false),
      new TableColumn('Ligne', '', 'fundName', null, null, null, null, false, false),
      new TableColumn('Statut', '', 'status', null, null, null, 'taskEvaluationStatus', false, false),
      new TableColumn(
        "Chargé(s) d'évaluation primaire du dossier",
        '',
        'userEvaluation',
        null,
        null,
        null,
        'userValidator',
        false,
        false,
      ),
      new TableColumn('Avis', '', 'evaluation', null, null, null, 'userValidator', false, false),
      new TableColumn('Commentaire', '', 'comment', null, null, null, 'userValidator', false, false),
      new TableColumn('Responsable de la décision finale ', '', 'userValidator', null, null, null, null, false, false),
      new TableColumn('Date de traitement ', '', 'validationDate', null, null, null, null, false, false),
      new TableColumn('Raison de rejet ', '', 'reasonOfRejection', null, null, null, null, false, false),
    ];

    return [...tableColumns];
  };
}
