import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export const DEAL_DETAILS_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'Deal Details',
};

export const SPV_DETAILS_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'NEW SPV',
};

export class TableConfig {
  public static readonly shortName = 'SPV.TABLE.SHORT_NAME';
  public static readonly dealName = 'SPV.TABLE.DEAL_NAME';
  public static readonly active = 'SPV.TABLE.ACTIVE';
  public static readonly juridiction = 'SPV.TABLE.JURIDITCION';
  public static readonly directors = 'SPV.TABLE.DIRECTORS';
  public static readonly signatories = 'SPV.TABLE.SIGNATORIES';

  /**
   * for the list of wachlist
   * @param toggle
   */
  public static readonly Company = 'WATCHLIST.TABLE.COMPANY';
  public static readonly Fund = 'WATCHLIST.TABLE.FUND';
  public static readonly Ccy = 'WATCHLIST.TABLE.CCY';
  public static readonly Office = 'WATCHLIST.TABLE.OFFICE';
  public static readonly Country = 'WATCHLIST.TABLE.COUNTRY';
  public static readonly Industry = 'WATCHLIST.TABLE.INDUSTRY';
  public static readonly DealSource = 'WATCHLIST.TABLE.DEAL_SOURCE';
  public static readonly StartDate = 'WATCHLIST.TABLE.START_DATE';
  public static getSpvTableColumns(toggle: FeatureToggleService): TableColumn[] {
    let spvTableColumns: TableColumn[] = [
      new TableColumn(
        this.shortName,
        'shortName',
        'shortName',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.shortName),
      ),
      new TableColumn(
        this.dealName,
        'deals.company.name',
        'dealName',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.dealName),
      ),
      new TableColumn(
        this.active,
        'active',
        'active',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.active),
      ),
      new TableColumn(
        this.juridiction,
        'juridiction',
        'juridiction',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.juridiction),
      ),
      new TableColumn(
        this.directors,
        'directors',
        'directors',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.directors),
      ),
      new TableColumn(
        this.signatories,
        'signatories',
        'signatories',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.signatories),
      ),
    ];
    return spvTableColumns;
  }

  public static getSpvFieldMapping(): Map<string, string> {
    let spvFieldMapping = new Map();
    spvFieldMapping.set('shortName', 'shortName');
    spvFieldMapping.set('deals.company.name', 'deals.company.name');
    spvFieldMapping.set('shortName', 'shortName');
    spvFieldMapping.set('juridiction', 'juridiction');

    return spvFieldMapping;
  }

  public static getWatchListTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.Company,
        'company.shortName',
        'companyShortName',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.Company),
      ),
      new TableColumn(
        this.Fund,
        'firstInvestment.investmentEntity.name',
        'investmentEntities',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.Fund),
      ),
      new TableColumn(
        this.Ccy,
        'currency.name',
        'currency',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.Ccy),
      ),
      new TableColumn(
        this.Office,
        'company.office.officeName',
        'office',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.Office),
      ),
      new TableColumn(
        this.Country,
        'company.country.name',
        'country',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.Country),
      ),
      new TableColumn(
        this.Industry,
        'company.sectors.name',
        'sectors',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Industry),
      ),
      new TableColumn(
        this.DealSource,
        'sourceName',
        'sourceName',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.DealSource),
      ),
      new TableColumn(
        this.StartDate,
        'creationDate',
        'creationDate',
        null,
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.StartDate),
      ),
    ];
  }

  public static getFieldMapping(): Map<string, string> {
    let watchListFieldMapping: Map<string, string> = new Map<string, string>();
    watchListFieldMapping.set('company.shortName', 'companyShortName');
    watchListFieldMapping.set(
      'firstInvestment.investmentEntity.name',
      'investmentEntities.firstInvestment.investmentEntity.name',
    );
    watchListFieldMapping.set('currency.name', 'currency.name');
    watchListFieldMapping.set('company.office.officeName', 'office.officeName');
    watchListFieldMapping.set('company.country.name', 'country.name');
    watchListFieldMapping.set('company.sectors.name', 'company.sectors.name');
    watchListFieldMapping.set('sourceName', 'sourceName');
    watchListFieldMapping.set('creationDate', 'identifiedDate');

    return watchListFieldMapping;
  }
}
export const DASHBOARD_COMPANIES_FILTER_FIELDS: string[] = ['company.shortName', 'meetings.type.value'];
