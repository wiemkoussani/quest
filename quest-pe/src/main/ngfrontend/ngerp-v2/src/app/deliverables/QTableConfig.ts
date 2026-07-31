import { TableColumn } from '../utils/models/table-column';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export class QTableConfig {
  constructor() {}
  public static taskName = 'DELIVERABLE_TASKS.TABLE.NAME';
  public static category = 'DELIVERABLE_TASKS.TABLE.CATEGORY';
  public static period = 'DELIVERABLE_TASKS.TABLE.PERIOD';
  public static disabled = 'DELIVERABLE_TASKS.TABLE.DISABLED';
  public static getDeliverableTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.taskName,
        'name',
        'name',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.taskName),
      ),
      new TableColumn(
        this.category,
        'category',
        'category',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.taskName),
      ),
      new TableColumn(
        this.period,
        'period',
        'period',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.taskName),
      ),
      new TableColumn(
        this.disabled,
        '',
        'button',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.taskName),
      ),
    ];
  }

  public static metricName = 'DELIVERABLE_METRICS.TABLE.NAME';
  public static metricCategory = 'DELIVERABLE_METRICS.TABLE.CATEGORY';
  public static metricEdit = 'DELIVERABLE_METRICS.TABLE.EDIT';
  public static metricClone = 'DELIVERABLE_METRICS.TABLE.CLONE';
  public static metricInstance = 'DELIVERABLE_METRICS.TABLE.SHOW_INSTANCE';
  public static metricDelete = 'DELIVERABLE_METRICS.TABLE.DELETE';
  public static metricDescription = 'DELIVERABLE_METRICS.TABLE.DESCRIPTION';

  public static getTemplateTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.metricName,
        'name',
        'name',
        null,
        null,
        '',
        'template-field-column',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.metricName),
      ),
      new TableColumn(
        this.metricCategory,
        'category',
        'category',
        null,
        null,
        '',
        'template-field-column',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.metricCategory),
      ),
      new TableColumn(
        this.metricDescription,
        'description',
        'description',
        null,
        null,
        '',
        'template-description-column',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.metricDescription),
      ),
      new TableColumn(
        this.metricEdit,
        'edit',
        'edit',
        null,
        null,
        '',
        'template-button-column',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.metricEdit),
      ),
      new TableColumn(
        this.metricClone,
        '',
        'buttonClone',
        null,
        null,
        '',
        'template-button-column',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.metricClone),
      ),
      new TableColumn(
        this.metricInstance,
        '',
        'buttonInstance',
        null,
        null,
        '',
        'template-button-column',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.metricInstance),
      ),
      new TableColumn(
        this.metricDelete,
        '',
        'buttonDelete',
        null,
        null,
        '',
        'template-button-column',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.metricDelete),
      ),
    ];
  }

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    return fieldMapping;
  }
}
