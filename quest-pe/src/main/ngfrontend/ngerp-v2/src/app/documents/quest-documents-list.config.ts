import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import { entityBuilderTypeEnum } from '../utils/services/entity-component-builder.service';

export class TableConfig {
  public static documentName = 'DOCUMENT.TABLE.NAME';
  public static relatedTo = 'DOCUMENT.TABLE.RELATED_TO';
  public static categories = 'DOCUMENT.TABLE.CATEGORIES';
  public static year = 'DOCUMENT.TABLE.YEAR';
  public static description = 'DOCUMENT.TABLE.DESCRIPTION';
  public static uploadDate = 'DOCUMENT.TABLE.DATE';
  public static grantStatus = 'DOCUMENT.TABLE.GRANT_STATUS';

  public static getDocumentsTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.documentName,
        'name',
        'name',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.documentName),
      ),
      new TableColumn(
        this.relatedTo,
        'relatedTo.name',
        'relatedTo',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.relatedTo),
      ),
      new TableColumn(
        this.categories,
        'categories.name',
        'categories',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.categories),
      ),
      new TableColumn(
        this.year,
        'year',
        'year',
        'year',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.year),
      ),
      new TableColumn(
        this.description,
        'description',
        'description',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.description),
      ),
    ];
  }

  public static getConversationDocumentsTableColumns(toggle: FeatureToggleService): TableColumn[] {
    let column = new TableColumn(
      '',
      'selection',
      'selection',
      null,
      null,
      '',
      '',
      false,
      false,
      false,
      false,
      '60px',
      true,
    );
    const columns = this.getDocumentsTableColumns(toggle);
    columns.unshift(column);
    return columns;
  }

  public static getGrantDocumentsTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.documentName,
        'name',
        'name',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.documentName),
      ),
      new TableColumn(
        this.relatedTo,
        'relatedTo.name',
        'relatedTo',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.relatedTo),
      ),
      new TableColumn(
        this.categories,
        'categories.name',
        'categories',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.categories),
      ),
      new TableColumn(
        this.year,
        'year',
        'year',
        'year',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.year),
      ),
      new TableColumn(
        this.description,
        'description',
        'description',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.description),
      ),
      new TableColumn(
        this.uploadDate,
        'uploadDate',
        'uploadDate',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        true,
      ),
      new TableColumn(
        this.grantStatus,
        'grantStatus',
        'grantStatus',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        true,
      ),
    ];
  }

  public static getFundDocumentsTableColumns = (translate: TranslateService): TableColumn[] => {
    let translateData: any;
    translate.get('TABLE').subscribe((data) => {
      translateData = data;
    });
    let tableColumns = [
      new TableColumn(translateData.NAME, 'name', 'name'),
      new TableColumn(translateData.FUND, 'africinvestEntity.summary.name', 'fund'),
      new TableColumn(translateData.CATEGORIES, 'categories.name', 'categories', null, null, null, '', false, false),
      new TableColumn(translateData.YEAR, 'year', 'year', 'year', null),
      new TableColumn('Description', 'description', 'description'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    fieldMapping.set('africinvestEntity.summary.name', 'africInvestEntityDto.name');
    fieldMapping.set('relatedTo.name', 'relatedTo');
    fieldMapping.set('category', 'category');
    fieldMapping.set('year', 'year');
    fieldMapping.set('description', 'description');
    return fieldMapping;
  }

  public static convertor(entry: any) {
    entry.relatedTo = entry.relatedTo.map((elem) => {
      return Object.keys(entityBuilderTypeEnum).some((key) => key === elem['type'])
        ? { id: elem.id, type: elem.type, name: elem.name, clickable: true }
        : { id: elem.id, type: elem.type, name: elem.name, clickable: false };
    });
    return entry;
  }
}
