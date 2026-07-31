import { TableColumn } from '../utils/models/table-column';
import { Deal } from 'models-lib';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export class TableConfig {
  public static getDealsTableColumns(featureToggleService: FeatureToggleService): TableColumn[] {
    let allDealsTableColumns: TableColumn[] = [
      new TableColumn(
        'TABLE.COMPANY',
        'company.shortName',
        'companyShortName',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.COMPANY'),
          true
      ),
      new TableColumn(
        'TABLE.DEAL_TEMP',
        'hotDeal.rank',
        'hotDeal',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.DEAL_TEMP'),
      ),
      new TableColumn(
        'TABLE.FUNDS',
        'firstInvestment.investmentEntity.name',
        'investmentEntities',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.FUNDS'),
      ),
      new TableColumn(
        'TABLE.DEAL_STATUS',
        'dynamicLifeCycle.workflowInstance.currentStatus.label',
        'dealStatus',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.DEAL_STATUS'),
      ),
      new TableColumn(
        'TABLE.SUB_STATUS',
        'subStatus.value',
        'subStatus',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.SUB_STATUS'),
      ),
      new TableColumn(
        'TABLE.TYPE',
        'investmentType',
        'investmentType',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.TYPE'),
      ),
      new TableColumn(
        'TABLE.SECTORS',
        'company.sectors.genericName',
        'sectors',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.SECTORS'),
      ),
      new TableColumn(
        'TABLE.REGION',
        'company.country.genericName',
        'country',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.REGION'),
      ),
      new TableColumn(
        'DEAL.FUND_INVESTMENT_SIZE',
        '',
        'investmentSize',
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        false,
        null,
        featureToggleService.isVisible('DEAL.FUND_INVESTMENT_SIZE'),
      ),
      new TableColumn(
        'TABLE.CCY',
        'currency.name',
        'currency',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.CCY'),
      ),
      new TableColumn(
        'TABLE.OFFICE',
        'company.office.officeName',
        'office',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible('TABLE.OFFICE'),
      ),
    ];
    return [...allDealsTableColumns];
  }

  public static getFieldMapping(): Map<string, string> {
    let allDealsFieldMapping: Map<string, string> = new Map<string, string>();
    allDealsFieldMapping.set('company.shortName', 'companyShortName');
    allDealsFieldMapping.set('hotDeal.rank', 'hotDeal');
    allDealsFieldMapping.set(
      'firstInvestment.investmentEntity.name',
      'investmentEntities.firstInvestment.investmentEntity.name',
    );
    allDealsFieldMapping.set('dynamicLifeCycle.workflowInstance.currentStatus.label', 'dealStatus');
    allDealsFieldMapping.set('subStatus.value', 'subStatus');
    allDealsFieldMapping.set('currency.name', 'currency');
    allDealsFieldMapping.set('company.office.officeName', 'office.officeName');
    allDealsFieldMapping.set('company.country.genericName', 'country.name');
    allDealsFieldMapping.set('company.sectors.genericName', 'sectorNames');
    allDealsFieldMapping.set('creationDate', 'identifiedDate');
    allDealsFieldMapping.set('company.africinvestSector.value', 'africinvestSector');
    allDealsFieldMapping.set('sourceName', 'dealSource');
    allDealsFieldMapping.set('investmentType', 'investmentType');

    return allDealsFieldMapping;
  }

  public static converter = (entry): Deal => {
    let deal: Deal = new Deal();
    deal.convertToDeal(entry);
    return deal;
  };
}
