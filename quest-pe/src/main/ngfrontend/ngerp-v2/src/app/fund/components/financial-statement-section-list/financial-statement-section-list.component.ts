import { TranslateService } from '@ngx-translate/core';
import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { TableDirective, AuditComponent } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { FinancialStatementService } from '../../services/financial-statement.service';
import { TableConfig, FinancialStatementsTableConfig, FINANCIAL_STATEMENT_CONFIG } from '../../fund.config';
import { FinancialStatement } from '../../models/financial-statement';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { FinancialStatementTypeEnum } from '../../models/financial-statement-type.enum';
import { FinancialPostionStatementComponent } from '../financial-postion-statement/financial-postion-statement.component';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FinancialStatementFilter } from '../../models/financial-statement-filter';
import { ComprehensiveIncomeStatementComponent } from '../comprehensive-income-statement/comprehensive-income-statement.component';
import { ChangesInNetAssetsStatementComponent } from '../changes-in-net-assets-statement/changes-in-net-assets-statement.component';
import { CashflowsStatementComponent } from '../cashflows-statement/cashflows-statement.component';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-financial-statement-section-list',
  templateUrl: './financial-statement-section-list.component.html',
  styleUrls: ['./financial-statement-section-list.component.css'],
})
export class FinancialStatementSectionListComponent extends AuditComponent implements OnInit {
  tableDirective: TableDirective;
  tableUtil = new TableUtil(
    this.statementService.loadStatementsPage,
    this.statementService.getFinancialStatementsTableColumns,
    null,
    FinancialStatementsTableConfig.getFieldMapping(),
  );
  financialStatements: FinancialStatement[];
  filter: FinancialStatementFilter = new FinancialStatementFilter();
  infoByType: Map<FinancialStatementTypeEnum, any> = new Map();

  constructor(
    private statementService: FinancialStatementService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private translate: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.financialStatements = [];
    this.infoByType.set(FinancialStatementTypeEnum.FINANCIAL_POSITION, {
      component: FinancialPostionStatementComponent,
      title: 'Statement of Financial Position',
    });
    this.infoByType.set(FinancialStatementTypeEnum.COMPREHENSIVE_INCOME, {
      component: ComprehensiveIncomeStatementComponent,
      title: 'Statement of Comprehensive Income',
    });
    this.infoByType.set(FinancialStatementTypeEnum.CHANGES_IN_NET_ASSETS, {
      component: ChangesInNetAssetsStatementComponent,
      title: 'Statement of Changes in Net Assets Attributable to the Partners',
    });
    this.infoByType.set(FinancialStatementTypeEnum.CASHFLOWS, {
      component: CashflowsStatementComponent,
      title: 'Statement of Cash Flows',
    });
  }

  ngOnInit() {
    console.log(this.data);
    this.filter.funds.push(this.data.fund);
    this.statementService.revisionId = this.data.revisionId;
    this.statementService.readOnly = this.data.readOnly;
    this.statementService.fundId = this.data.fund.id;
    this.statementService.financialStatementType = this.data.section;
    this.statementService.filter.next(this.filter);
  }

  manageStatement(statement?: FinancialStatement) {
    var data = { fund: this.data.fund, statement: null, isReadOnlyAccessRights: this.data.isReadOnlyAccessRights };
    !isNil(statement) ? (data.statement = statement) : noop();
    this.windowService
      .openWindowDeprecated(
        this.infoByType.get(this.data.section).component,
        data,
        this.windowConfigService.createConfig(FINANCIAL_STATEMENT_CONFIG, this.infoByType.get(this.data.section).title),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadTable();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            `${this.infoByType.get(this.data.section).title} saved`,
            'Success',
          );
        });
      });
  }

  deleteStatement(statement: FinancialStatement) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this statement ?')
      .subscribe(() => {
        this.statementService.deleteStatement(statement.id).subscribe((res) => {
          this.tableDirective.reloadTable();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Statement deleted successfully',
            'Success',
          );
        });
      });
  }

  editDblClickEventHandler(statement?: FinancialStatement) {
    this.hasUpdateOperationAccess() ? this.manageStatement(statement) : noop();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  viewHistory(financialStatement) {
    console.log(financialStatement);
    let entityName;
    switch (financialStatement.type) {
      case FinancialStatementTypeEnum.CASHFLOWS: {
        entityName = 'CashflowsStatement';
        break;
      }
      case FinancialStatementTypeEnum.CHANGES_IN_NET_ASSETS: {
        entityName = 'ChangesInNetAssetsStatement';
        break;
      }
      case FinancialStatementTypeEnum.COMPREHENSIVE_INCOME: {
        entityName = 'ComprehensiveIncomeStatement';
        break;
      }
      case FinancialStatementTypeEnum.FINANCIAL_POSITION: {
        entityName = 'FinancialPositionStatement';
        break;
      }
      default: {
        break;
      }
    }
    var data = { entity: financialStatement, entityName };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'Revisions'),
      )
      .then(() => {});
  }
}
