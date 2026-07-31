import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { DealNameDto } from 'src/app/pipeline/models/deal-name-dto';
import { ConfirmationDialogService, WindowConfigService, WindowService, Util } from 'window-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { VALUATION_CONFIG } from 'src/app/valuation/valuation-config';
import { PerformanceSimulationHistory } from '../../models/performance-simulation-history';
import { PortfolioHistory } from '../../models/portfolio-history';
import { PortfolioHeaderConfig } from '../../portfolio-company.config';
import { PortfolioService } from '../../services/portfolio.service';
import { AddPerformanceSimulationHistoryComponent } from '../add-performance-simulation-history/add-performance-simulation-history.component';
import { isNil } from 'lodash';
import { PortfolioHistoryUpdate } from '../../models/portfolio-history-update';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { TranslateService } from '@ngx-translate/core';
@Component({
  selector: 'app-portfolio-history',
  templateUrl: './portfolio-history.component.html',
  styleUrls: ['./portfolio-history.component.css'],
})
export class PortfolioHistoryComponent extends AuditComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  dealId: number;
  totalHistories: any;
  portfolioHistory: PortfolioHistory = new PortfolioHistory();
  portfolioColumnName: any[];
  deletedSimulations: number[] = [];

  editMode: boolean;
  constructor(
    private portfolioService: PortfolioService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private toggleService: FeatureToggleService,
    private translateService: TranslateService,
    private confirmationDialogService: ConfirmationDialogService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.dealId = this.data.dealId;
    this.initializeColumns();
    this.getHistory();
  }

  initializeColumns() {
    let headerConfig = new PortfolioHeaderConfig(this.toggleService, this.translateService);
    this.portfolioColumnName = [
      { header: 'Investment/Divestment Indicators', field: '', style: 'block', isTitle: true },
      { header: 'Investment Date', field: 'firstInvestmentDate', style: 'history-rows', isTitle: false, isDate: true },
      {
        header: headerConfig.headerMap.get('defaultHeader').E_V_DATE,
        field: 'lastDivestmentValoDate',
        style: 'history-rows',
        isTitle: false,
        isDate: true,
      },
      {
        header: headerConfig.headerMap.get('defaultHeader').Exit_DATE,
        field: 'lastDivestmentDate',
        style: 'history-rows',
        isTitle: false,
        isDate: true,
      },
      { header: 'Invested In Equity', field: 'investedInEquity', style: 'history-rows', isTitle: false },
      { header: 'Invested In Debt', field: 'investedInDebt', style: 'history-rows', isTitle: false },
      { header: 'Total Invested', field: 'totalInvested', style: 'history-rows', isTitle: false },
      {
        header: headerConfig.headerMap.get('defaultHeader').HELD,
        field: 'held',
        style: 'history-rows',
        isTitle: false,
      },
      {
        header: headerConfig.headerMap.get('defaultHeader').DIV,
        field: 'divested',
        style: 'history-rows',
        isTitle: false,
      },
      { header: 'Realized Indicators', field: '', style: 'block', isTitle: true },
      {
        header: headerConfig.headerMap.get('defaultHeader').C_EX,
        field: 'costOfExited',
        style: 'history-rows',
        isTitle: false,
      },
      {
        header: headerConfig.headerMap.get('defaultHeader').DIV_INV,
        field: 'dividendsAndInterests',
        style: 'history-rows',
        isTitle: false,
      },
      {
        header: headerConfig.headerMap.get('defaultFullHeader').EX_PROC,
        field: 'realizedProceeds',
        style: 'history-rows',
        isTitle: false,
      },
      {
        header: headerConfig.headerMap.get('defaultHeader').C_GAIN,
        field: 'capitalGain',
        style: 'history-rows',
        isTitle: false,
      },
      {
        header: headerConfig.headerMap.get('defaultHeader').C_Mult,
        field: 'costMultiple',
        style: 'history-rows',
        isTitle: false,
      },
      { header: 'Gross Irr', field: 'grossIrr', style: 'history-rows', isTitle: false },
      { header: 'Unrealized Indicators', field: '', style: 'block', isTitle: true },
      {
        header: headerConfig.headerMap.get('defaultHeader').C_UNR,
        field: 'costOfUnrealized',
        style: 'history-rows',
        isTitle: false,
      },
      {
        header: headerConfig.headerMap.get('defaultHeader').DIV_INV,
        field: 'unrealizedDividendsAndInterests',
        style: 'history-rows',
        isTitle: false,
      },
      { header: 'FMV', field: 'fmv', style: 'history-rows', isTitle: false },
      {
        header: headerConfig.headerMap.get('defaultHeader').C_GAIN,
        field: 'unrealizedCapitalGain',
        style: 'history-rows',
        isTitle: false,
      },
      {
        header: headerConfig.headerMap.get('defaultHeader').C_Mult,
        field: 'unrealizedCostMultiple',
        style: 'history-rows',
        isTitle: false,
      },
      { header: 'Unrealized Gross Irr', field: 'unrealizedGrossIrr', style: 'history-rows', isTitle: false },
      {
        header: 'Valuation Method',
        field: 'valuationMethod.value',
        style: 'history-rows',
        isTitle: false,
        skipFormatting: true,
      },
      { header: 'Overall Indicators', field: '', style: 'block', isTitle: true },
      {
        header: headerConfig.headerMap.get('defaultHeader').C_GAIN,
        field: 'overallCapitalGain',
        style: 'history-rows',
        isTitle: false,
      },
      {
        header: headerConfig.headerMap.get('defaultHeader').C_Mult,
        field: 'overallCostMultiple',
        style: 'history-rows',
        isTitle: false,
      },
      { header: 'Overall Gross Irr', field: 'overallGrossIrr', style: 'history-rows', isTitle: false },
    ];
  }
  getHistory() {
    this.portfolioService.getPortfolioHistory(this.dealId).subscribe((res) => {
      this.portfolioHistory = res;
    });
  }

  editHistory(performanceHistory: PerformanceSimulationHistory, index: number) {
    this.editMode = true;
    this.addHistory(performanceHistory, index);
  }

  addHistory(performanceHistory?: PerformanceSimulationHistory, index?: number) {
    let data = { dealId: this.dealId, portfolioHistory: this.portfolioHistory, performanceHistory };
    this.windowService
      .openWindow(
        AddPerformanceSimulationHistoryComponent,
        data,
        this.windowConfigService.createConfig(VALUATION_CONFIG, 'Add History'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.editMode
            ? (this.portfolioHistory.simulationsHistory[index] = res)
            : this.portfolioHistory.simulationsHistory.push(res);
        });
      });
  }

  removeHistory(performanceHistory: PerformanceSimulationHistory, index: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this column ?').subscribe(() => {
      let history = this.portfolioHistory.simulationsHistory.splice(index, 1)[0];
      if (history.id != null) {
        this.deletedSimulations.push(history.id);
      }
    });
  }
  save() {
    this.portfolioHistory.deal = new DealNameDto();
    this.portfolioHistory.deal.id = this.data.dealId;
    let portfolioHistoryUpdate: PortfolioHistoryUpdate = {
      deletedSimulationsId: this.deletedSimulations,
      portfolioHistory: this.portfolioHistory,
    };
    this.portfolioService.savePortfolioHistory(portfolioHistoryUpdate).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Changes saved successfully",',
        'Success',
      );
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  getFieldValueFromObjectPath(object, path) {
    let value = Util.getValue(object, path);
    return path == 'valuationMethod.value' && isNil(value) ? '-' : value;
  }

  onPageChange(event) {}

  setPage(data, page) {}
}
