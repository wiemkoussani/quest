import { TableColumn } from '../../utils/models/table-column';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';

export class TableColumnFeesHistoryService {
  public static date = 'FEES_HISTORY.TABLE.DATE';
  public static invoiced = 'FEES_HISTORY.TABLE.INVOICED';
  public static paidLcy = 'FEES_HISTORY.TABLE.PAID_LCY';
  public static paidFcy = 'FEES_HISTORY.TABLE.PAID_FCY';
  public static description = 'FEES_HISTORY.TABLE.DESCRIPTION';

  public static getFeesHistoryTableColumns(featureToggleService: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.date,
        'date',
        'date',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible(this.date),
      ),
      new TableColumn(
        this.invoiced,
        'invoicedInLcy',
        'invoiced',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible(this.invoiced),
      ),
      new TableColumn(
        this.paidLcy,
        'paidInLcy',
        'paidLcy',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible(this.paidLcy),
      ),
      new TableColumn(
        this.description,
        'description',
        'description',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible(this.description),
      ),
      new TableColumn(
        this.paidFcy,
        'paidInFcy',
        'paidFcy',
        null,
        null,
        null,
        null,
        null,
        null,
        false,
        false,
        null,
        featureToggleService.isVisible(this.paidFcy),
      ),
    ];
  }
}
