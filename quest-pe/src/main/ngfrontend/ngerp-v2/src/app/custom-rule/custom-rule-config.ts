import { TableColumn } from '../utils/models/table-column';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import { key } from 'flatpickr/dist/types/locale';

export class TableConfig {
  public static ruleName = 'COMPLIANCE.TABLE.RULE_NAME';
  public static createdBy = 'COMPLIANCE.TABLE.CREATED_BY';
  public static scope = 'COMPLIANCE.TABLE.SCOPE';
  public static relatedFields = 'COMPLIANCE.TABLE.RELATED_FIELDS';
  public static description = 'COMPLIANCE.TABLE.DESCRIPTION';

  public static getRuleTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      createInstanceFromObject(TableColumn, {
        header: this.ruleName,
        field: 'label',
        template: 'Label',
        clientVisible: toggle.isVisible(this.ruleName),
      }),
      createInstanceFromObject(TableColumn, {
        header: this.createdBy,
        field: 'createdBy',
        template: 'User',
        clientVisible: toggle.isVisible(this.createdBy),
      }),
      createInstanceFromObject(TableColumn, {
        header: this.scope,
        field: 'scope',
        template: 'Scope',
        clientVisible: toggle.isVisible(this.scope),
      }),
      createInstanceFromObject(TableColumn, {
        header: this.relatedFields,
        field: 'relatedFields',
        template: 'Related Fields',
        clientVisible: toggle.isVisible(this.relatedFields),
      }),
      createInstanceFromObject(TableColumn, {
        header: this.description,
        field: 'description',
        template: 'Description',
        clientVisible: toggle.isVisible(this.description),
      }),
    ];
  }

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('label', 'label');
    fieldMapping.set('scope', 'scope');
    fieldMapping.set('createdBy', 'user');
    fieldMapping.set('relatedFields', 'relatedFields');
    fieldMapping.set('description', 'description');
    return fieldMapping;
  }
}

const createInstanceFromObject = <T>(type: new (...args: any[]) => T, par: Partial<T>, ...args: any[]): T => {
  let instance = new type(...args);
  instance = { ...instance, ...par };
  return instance;
};
