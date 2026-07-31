import { TranslateService } from '@ngx-translate/core';
import { TableColumn } from 'models-lib';

export class BudgetConfig {
  public static getBudgetListTableColumns = (translateService: TranslateService): TableColumn[] => {
    let BudgetsTranslateData;
    translateService.get('BUDGET').subscribe((res) => {
      BudgetsTranslateData = res;
    });
    return [
      new TableColumn(BudgetsTranslateData.LABEL, 'label', 'label', null, null, '', '', false, false),
      new TableColumn(BudgetsTranslateData.CATEGORY, 'category', 'category', null, null, '', '', false, false),
      new TableColumn(BudgetsTranslateData.DESCRIPTION, 'description', 'description', null, null, '', '', false, false),
      new TableColumn(BudgetsTranslateData.VALUE, 'value', 'value', null, null, '', '', false, false),
      new TableColumn(BudgetsTranslateData.CURRENCY, 'currency', 'currency', null, null, '', '', false, false),
    ];
  };

  public static getBudgetListFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    return fieldMapping;
  };
}
