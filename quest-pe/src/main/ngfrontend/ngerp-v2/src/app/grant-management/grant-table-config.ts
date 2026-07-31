import { TranslateService } from '@ngx-translate/core';
import { TableColumn } from '../utils/models/table-column';

export class FtiGrantTableConfig {
  public static getFtiGrantsTableColumns = (translate: TranslateService): TableColumn[] => {
    var translateData: any;
    translate.get('GRANT').subscribe((data: any) => {
      translateData = data;
    });

    let tableColumns = [
      new TableColumn(translateData.PROMOTER, 'promoter', 'promoter'),
      new TableColumn(translateData.COMPANY, 'company', 'company'),
      new TableColumn(
        translateData.BENEFIT_GRANT_DECISION_NUMBER,
        'benefitGrantDecisionNumber',
        'benefitGrantDecisionNumber',
      ),
      new TableColumn(
        translateData.DECLARATION_DEPOSIT_CERTIFICATE_NUMBER,
        'declarationDepositCertificateNumber',
        'declarationDepositCertificateNumber',
      ),
      new TableColumn(translateData.BENEFIT_NAME, 'benefitName', 'benefitName'),
      new TableColumn(translateData.GRANT_STATUS, 'status', 'status'),
    ];

    return [...tableColumns];
  };

  public static getFtiGrantFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('promoter', 'promoter');
    fieldMapping.set('company', 'company');
    fieldMapping.set('benefitGrantDecisionNumber', 'benefitGrantDecisionNumber');
    fieldMapping.set('declarationDepositCertificateNumber', 'declarationDepositCertificateNumber');
    fieldMapping.set('benefitName', 'benefitName');
    fieldMapping.set('status', 'status');

    return fieldMapping;
  }
  public static getPromoterFtiGrantsTableColumns = (translate: TranslateService): TableColumn[] => {
    var translateData: any;
    translate.get('GRANT').subscribe((data: any) => {
      translateData = data;
    });

    let tableColumns = [
      new TableColumn(
        translateData.BENEFIT_GRANT_DECISION_NUMBER,
        'benefitGrantDecisionNumber',
        'benefitGrantDecisionNumber',
      ),
      new TableColumn(
        translateData.DECLARATION_DEPOSIT_CERTIFICATE_NUMBER,
        'declarationDepositCertificateNumber',
        'declarationDepositCertificateNumber',
      ),
      new TableColumn(translateData.COMPANY, 'company', 'company'),
      new TableColumn(translateData.BENEFIT_NAME, 'benefitName', 'benefitName'),
      new TableColumn(translateData.GRANT_STATUS, 'status', 'status'),
    ];

    return [...tableColumns];
  };

  public static getPromoterFtiGrantFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('benefitGrantDecisionNumber', 'benefitGrantDecisionNumber');
    fieldMapping.set('declarationDepositCertificateNumber', 'declarationDepositCertificateNumber');
    fieldMapping.set('company', 'company');
    fieldMapping.set('benefitName', 'benefitName');
    fieldMapping.set('status', 'status');

    return fieldMapping;
  }
}
