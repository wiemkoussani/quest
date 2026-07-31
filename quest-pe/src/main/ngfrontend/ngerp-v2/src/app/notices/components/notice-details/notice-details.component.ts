import { Component, OnInit, Input, Renderer2, ViewChild, ElementRef } from '@angular/core';
import { NoticesService } from '../../services/notices.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AddDrawdownComponent } from '../add-drawdown/add-drawdown.component';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_FUND } from 'window-lib';
import { ADD_DRAWDOWN_CONFIG, ALLOCATION_TYPES, NOTICE_REPORT_CONFIG } from '../../notices-config';
import { Drawdown } from '../../models/drawdown';
import { DrawdownSubType } from '../../models/drawdown-sub-type';
import { DrawdownSubTypeRecord } from '../../models/drawdown-sub-type-record';
import { AddDrawdownSubTypeComponent } from '../add-drawdown-sub-type/add-drawdown-sub-type.component';
import { isNil } from 'lodash';
import { noop, BehaviorSubject, of } from 'rxjs';
import { NoticeInvestor } from '../../models/Notice-investor';
import { DrawdownSubTypeDistribution } from '../../models/drawdown-sub-type-distribution';
import { DrawdownDistributionStats } from '../../models/drawdown-distribution-stats';
import { DrawdownDistributionState } from '../../models/drawdown-distribution-state';
import { skip, debounceTime, switchMap, tap, min } from 'rxjs/operators';
import { StatsDto } from '../../models/stats-dto';
import { OverlayPanel } from 'primeng/overlaypanel';
import { NoticeReportConfigComponent } from '../notice-report-config/notice-report-config.component';
import { NoticePDFInfoDto } from '../../models/notice-pdf-info-dto';
import { Notice } from '../../models/notice';
import { AllocationTypeEnum } from '../../models/allocation-type-enum';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-notice-details',
  templateUrl: './notice-details.component.html',
  styleUrls: ['./notice-details.component.css'],
  providers: [],
})
export class NoticeDetailsComponent extends AuditComponent implements OnInit {
  @Input() fund: any;
  @Input() drawdowns: Drawdown[];
  @Input() noticeId: number;
  @Input() noticeIssueDate: Date;
  @Input() noticeDueDate: Date;
  investors: NoticeInvestor[] = [];
  selectedInvestor: number = -1;
  columns: Drawdown[] = [];
  totalAmount: number = 0;
  valueChangeSubject: BehaviorSubject<any> = new BehaviorSubject<any>({});
  selectedSubType: DrawdownSubType;
  componentName: any;
  shareholdingIcon = 'fas fa-chart-pie chart-icon';
  cumulativeIcon = 'fas fa-chart-line chart-icon';
  statsIcon = '';

  constructor(
    private translateService: TranslateService,
    private noticeService: NoticesService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.initializeTable();
    this.valueChangeSubject
      .pipe(
        skip(1),
        debounceTime(1000),
        switchMap(() => this.getValue()),
        tap((obj: any) => this.updateStats(obj)),
      )
      .subscribe();
  }

  getValue() {
    return of(this.valueChangeSubject.getValue());
  }

  async getInvestors() {
    var infoDto: NoticePDFInfoDto = new NoticePDFInfoDto(this.isGlobalByFund(), this.noticeId, this.noticeIssueDate);
    await this.noticeService
      .getInvestorsByFund(this.fund.id, infoDto)
      .toPromise()
      .then((res) => {
        this.investors = res;
        this.totalAmount = this.investors.reduce((sum, investor) => sum + investor.stats.totalCommitment, 0);
        this.initializeStatsPerColumn();
      });
  }

  initializeStatsPerColumn() {
    this.columns.map((drawdown: Drawdown) => {
      if (Object.entries(drawdown.statsByInvestor).length != 0) {
        drawdown.statsByInvestor = new Map(Object.entries(drawdown.statsByInvestor));
        this.investors
          .filter((investor) => !Array.from(drawdown.statsByInvestor.keys()).includes(String(investor.investor.id)))
          .map((investor) => {
            drawdown.statsByInvestor.set(
              String(investor.investor.id),
              new DrawdownDistributionStats({ ...investor.investor }),
            );
          });
      } else {
        drawdown.statsByInvestor = new Map<string, DrawdownDistributionStats>();
        this.investors.map((investor) => {
          let record = new DrawdownDistributionStats(investor.investor, { ...drawdown });
          delete record.drawdown.stats;
          delete record.drawdown.statsByInvestor;
          delete record.drawdown.drawdownSubTypeList;
          drawdown.statsByInvestor.set(String(investor.investor.id), record);
        });
      }
    });
    this.updateDrawdownsDistributions();
  }
  async initColumn() {
    await this.noticeService
      .getDrawdownsByNoticeId(this.noticeId)
      .toPromise()
      .then((res) => {
        this.drawdowns = [...res];
        this.createDrawdownsTable(res);
      });
  }

  async createDrawdownsTable(drawdowns: any[]) {
    if (!isNil(drawdowns)) {
      this.columns = [...drawdowns];
      this.columns.map((drawdown) => {
        drawdown.state = new DrawdownDistributionState();
        drawdown.drawdownSubTypeList.map((drawdownSubType) => {
          drawdownSubType.recordByInvestor = new Map(Object.entries(drawdownSubType.recordByInvestor));
        });
      });
    }
  }

  async initializeTable() {
    if (this.isGlobalByFund() || (!isNil(this.data) && this.data.readOnly)) {
      this.createDrawdownsTable(this.drawdowns);
    } else if (!isNil(this.noticeId)) {
      await this.initColumn();
    }
    await this.getInvestors().then(() => {
      this.columns.map((drawdown) => {
        drawdown.drawdownSubTypeList.map((drawdownSubType) => {
          this.investors
            .filter(
              (investor) => !Array.from(drawdownSubType.recordByInvestor.keys()).includes(String(investor.investor.id)),
            )
            .map((investor) => {
              drawdownSubType.recordByInvestor.set(
                String(investor.investor.id),
                new DrawdownSubTypeRecord({ ...investor.investor }),
              );
            });
          drawdownSubType.recordByInvestor.forEach((value, key) => {
            this.investors
              .filter((inv) => inv.investor.id == +key)
              .map((res) => {
                isNil(value.amountPercentage) ? (value.amountPercentage = res.stats.commitmentPortion) : noop();
                value.stats = res.stats;
              });
          });
        });
      });
    });
    //await this.initTableHeight();
  }

  addDrawDown() {
    let data = { isEditMode: false, noticeDueDate: this.noticeDueDate };
    let windowConf = { ...ADD_DRAWDOWN_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.manageDrawdown;
    this.windowService
      .openWindowDeprecated(
        AddDrawdownComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_DRAWDOWN_DISTRIBUTION),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.updateColumns(this.createDrawdownDistribution(res));
        });
      });
  }
  editDrawdown(drawdown: Drawdown, indexDrawdown: number) {
    let data = { entity: drawdown, type: drawdown.type, isEditMode: true };
    let date = !isNil(drawdown.date) ? new Date(drawdown.date).toLocaleDateString('en-GB') : '';
    let windowConf = { ...ADD_DRAWDOWN_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.manageDrawdown;
    this.windowService
      .openWindowDeprecated(
        AddDrawdownComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `${this.componentName.EDIT}${drawdown.label}-${date}`),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.columns[indexDrawdown] = { ...res };
        });
      });
  }

  addDrawdownSubType(drawdown: Drawdown, indexDrawdown: number) {
    let data = { type: drawdown.type };
    this.windowService
      .openWindowDeprecated(
        AddDrawdownSubTypeComponent,
        data,
        this.windowConfigService.createConfig(ADD_DRAWDOWN_CONFIG, this.componentName.ADD),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          let drawdownSubType = this.createDrawdownSubType(res);
          drawdownSubType.order = this.columns[indexDrawdown].drawdownSubTypeList.length;
          this.getInvestorsContribution(drawdownSubType, drawdown, indexDrawdown, true);
        });
      });
  }

  editDrawdownSubType(subType, indexDrawdown, indexSubType) {
    let data = { entity: subType };
    this.windowService
      .openWindowDeprecated(
        AddDrawdownSubTypeComponent,
        data,
        this.windowConfigService.createConfig(ADD_DRAWDOWN_CONFIG, this.componentName.EDIT),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          res.showPencil = false;
          this.columns[indexDrawdown].drawdownSubTypeList[indexSubType] = this.createDrawdownSubType(res);
          this.getInvestorsContribution(
            this.columns[indexDrawdown].drawdownSubTypeList[indexSubType],
            this.columns[indexDrawdown],
            indexDrawdown,
            false,
          );
        });
      });
  }
  createDrawdownSubType(drawdownSubType: DrawdownSubType) {
    this.investors.map((investor) => {
      let recByInv = drawdownSubType.recordByInvestor.get(String(investor.investor.id));
      drawdownSubType.recordByInvestor.set(
        String(investor.investor.id),
        new DrawdownSubTypeRecord(
          investor.investor,
          true,
          investor.stats,
          investor.stats.commitmentPortion,
          !isNil(recByInv) ? recByInv.recallable : false,
          !isNil(recByInv) ? recByInv.id : null,
          !isNil(recByInv) ? recByInv.cashflowId : null,
        ),
      );
    });
    return drawdownSubType;
  }

  createDrawdownDistribution(drawdown: Drawdown) {
    this.investors.map((investor) => {
      drawdown.statsByInvestor.set(String(investor.investor.id), new DrawdownDistributionStats(investor.investor));
    });
    drawdown.orderInNotice = isNil(this.drawdowns) ? 0 : this.drawdowns.length;
    return drawdown;
  }

  async getInvestorsContribution(
    drawdownSubType: DrawdownSubType,
    drawdown: Drawdown,
    indexDrawdown: number,
    isNewSubType: boolean,
  ) {
    var dto: DrawdownSubTypeDistribution = new DrawdownSubTypeDistribution(
      drawdownSubType.amount,
      drawdownSubType.allocationType,
    );
    drawdownSubType.recordByInvestor.forEach((value, key) => {
      this.investors
        .filter((entry) => entry.investor.id == +key)
        .map((res) => {
          value.stats = { ...res.stats };
          value.stats.commitmentPortion = value.amountPercentage;
        });
      drawdownSubType.allocationType == AllocationTypeEnum.MANUALLY &&
      !isNil(drawdownSubType.records) &&
      drawdownSubType.records.length != 0
        ? (value.amount = drawdownSubType.records.find((record) => record.investor.id == +key).amount)
        : noop();
    });
    dto.records = Array.from(drawdownSubType.recordByInvestor.values());
    if (
      [
        AllocationTypeEnum.PERCENTAGE_OF_DRAWN_COMMITMENT,
        AllocationTypeEnum.PERCENTAGE_OF_REMAINING_COMMITMENT,
      ].includes(drawdownSubType.allocationType)
    ) {
      var columns: Drawdown[] = this.columns
        .slice(0, this.columns.indexOf(drawdown))
        .filter((drwdown) => drwdown.type == 'DRAWDOWN');
      columns.map((col) => {
        col.drawdownSubTypeList.forEach((subType) => {
          dto.previousRecords.push(...Array.from(subType.recordByInvestor.values()));
        });
      });
    }
    this.getInvestorsPercentageOfCommitmentContribution(drawdownSubType, drawdown, indexDrawdown, isNewSubType, dto);
  }

  async getInvestorsPercentageOfCommitmentContribution(
    drawdownSubType: DrawdownSubType,
    drawdown: Drawdown,
    indexDrawdown: number,
    isNewSubType: boolean,
    dto: DrawdownSubTypeDistribution,
  ) {
    await this.noticeService
      .calculateContributions(dto)
      .toPromise()
      .then((res) => {
        Array.from(drawdownSubType.recordByInvestor.values())
          .filter((record) => record.checked == true)
          .map((entry) => {
            entry.amount = res.filter(
              (distribution) => distribution.investor.id == entry.investor.id,
            )[0].stats.totalCommitment;
            [
              AllocationTypeEnum.PERCENTAGE_OF_DRAWN_COMMITMENT,
              AllocationTypeEnum.PERCENTAGE_OF_REMAINING_COMMITMENT,
            ].includes(drawdownSubType.allocationType)
              ? (entry.amountPercentage = res.filter(
                  (distribution) => distribution.investor.id == entry.investor.id,
                )[0].stats.commitmentPortion)
              : noop();
            isNewSubType ? (entry.recallable = drawdown.type == 'DISTRIBUTION') : noop();
          });
        if (isNewSubType) drawdown.drawdownSubTypeList.push(drawdownSubType);
        this.columns[indexDrawdown] = { ...drawdown };
        this.updateDrawdownsDistributions();
      });
    if (isNewSubType) {
      this.updateStats({ field: 'sharesIssued', column: this.columns[indexDrawdown], isInputEvent: false });
    } else {
      var statsByInvestor: Drawdown[] = this.columns.slice(indexDrawdown, this.columns.length);
      if (statsByInvestor.length != 0)
        this.updateStats({ field: 'sharesIssued', column: statsByInvestor[0], isInputEvent: false });
    }
    this.updateCumulativeAndStats(this.columns.indexOf(drawdown) + 1);
  }

  updateCumulativeAndStats(sliceIndex: number) {
    var nextCumulativeByInvestor: Drawdown[] = this.columns
      .slice(sliceIndex, this.columns.length)
      .filter((col) => col.state.isCumulativeVisible);
    var nextStatsByInvestor: Drawdown[] = this.columns
      .slice(sliceIndex, this.columns.length)
      .filter((col) => col.state.isStatsVisible);
    nextCumulativeByInvestor.map((column) => {
      this.updateCumulativeStats(column);
    });
    nextStatsByInvestor.map((column) => {
      this.updateStatsCalculation(column);
    });
  }

  onContributionChange(event, subType: DrawdownSubType, indexDrawdown: number, investor) {
    if (!event.checked) this.getDrawdownModel(subType, investor).amount = 0;
    this.getInvestorsContribution(subType, this.columns[indexDrawdown], indexDrawdown, false);
    if (!this.checkValidTotalPercentage(subType)) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Investors percentage distribution exceeds 100%',
        'Error',
      );
    }
  }

  onRecallableChange(indexDrawdown: number) {
    this.updateCumulativeAndStats(indexDrawdown);
  }

  getDrawdownModel(subType: DrawdownSubType, investor) {
    return subType.recordByInvestor.get(String(investor.investor.id));
  }

  updateColumns(drawdown: Drawdown) {
    this.columns.push(drawdown);
  }

  handleCumulativeStatVisibilty(drawdown: Drawdown) {
    drawdown.state.isCumulativeVisible = !drawdown.state.isCumulativeVisible;
    if (!drawdown.state.isCumulativeVisible) drawdown.state.isSubCumulativeVisible = false;
    drawdown.statsByInvestor.forEach((value, key) => {
      value.cumulativeContribution = 0;
      value.cumulativeDistribution = 0;
      value.recallable = 0;
      value.nonRecallable = 0;
      value.dividends = 0;
    });
    if (drawdown.state.isCumulativeVisible) {
      this.addColumns(5);
      this.updateCumulativeStats(drawdown);
    } else {
      this.removeColumns(5);
    }
  }

  handleStatsVisibilty(drawdown: Drawdown) {
    drawdown.state.isStatsVisible = !drawdown.state.isStatsVisible;
    drawdown.statsByInvestor.forEach((value, key) => {
      value.unfundedCommitment = 0;
      value.netCapitalContribution = 0;
    });
    if (drawdown.state.isStatsVisible) {
      this.addColumns(2);
      this.updateStatsCalculation(drawdown);
    } else {
      this.removeColumns(2);
    }
  }

  addColumns(n) {
    //this.test= this.test.concat(Array(n))
  }
  removeColumns(n) {
    //this.test.splice(this.test.length-n,n)
  }
  handleShareholdingStatVisibilty(drawdown: Drawdown) {
    drawdown.state.isShareholdingVisible = !drawdown.state.isShareholdingVisible;

    if (drawdown.state.isShareholdingVisible) {
      this.addColumns(4);
      var drwdwnsObj: any = this.isGlobalByFund() ? this.getCurrentNoticeDrawdowns(drawdown) : null;
      var statsByInvestor: Drawdown[] = this.isGlobalByFund()
        ? drwdwnsObj.drawdowns
        : this.columns.slice(0, this.columns.indexOf(drawdown) + 1);
      statsByInvestor.forEach((col) => {
        col.stats = [...Array.from(col.statsByInvestor.values())];
        col.drawdownSubTypeList.forEach((subType) => {
          subType.records = [...Array.from(subType.recordByInvestor.values())];
        });
      });
      var notice: Notice = this.isGlobalByFund() ? drwdwnsObj.notice : null;
      var statsDto: StatsDto = new StatsDto(
        this.isGlobalByFund() ? null : [...this.investors],
        [...statsByInvestor],
        this.fund.id,
        this.isGlobalByFund() && !isNil(notice) ? notice.id : this.noticeId,
        this.isGlobalByFund() && !isNil(notice) ? notice.issueDate : this.noticeIssueDate,
      );
      console.log(statsDto);
      this.noticeService.getShareholdingStats(statsDto).subscribe((res) => {
        res.stats.map((stat) => {
          var stats: DrawdownDistributionStats = Object.assign(
            new DrawdownDistributionStats(),
            drawdown.statsByInvestor.get(String(stat.investor.id)),
          );
          stats.setShareholdingStats(
            stat.sharesIssued,
            stat.numberOfShares,
            stat.percentageShareholding,
            stat.cumulativeIssuedNbOfShares,
            stat.cumulativeRedeemedNbOfShares,
          );
          drawdown.statsByInvestor.set(String(stat.investor.id), stats);
        });
        this.updateDrawdownsDistributions();
      });
    } else {
      this.removeColumns(4);
    }
  }

  isGlobalByFund(): boolean {
    return !isNil(this.data) && !isNil(this.data.isGlobalByFund);
  }

  handleEditOperation(subType, investor?) {
    if (isNil(investor)) {
      subType.showPencil = !this.isGlobalByFund();
      subType.percentageEditMode = false;
    } else {
      this.getDrawdownModel(subType, investor).showPencil = !this.isGlobalByFund();
      this.getDrawdownModel(subType, investor).percentageEditMode = false;
    }
  }

  editPercentage(subType, investor) {
    this.getDrawdownModel(subType, investor).percentageEditMode = true;
  }

  getStatModel(column: Drawdown, investor) {
    return column.statsByInvestor.get(String(investor.investor.id));
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onValueChange(column: Drawdown, investor, newValue) {
    if (this.getStatModel(column, investor)['sharesIssued'] != newValue) {
      this.getStatModel(column, investor)['sharesIssued'] = newValue;
      this.valueChangeSubject.next({ field: 'sharesIssued', amount: newValue, column, investor });
    }
  }

  onSubTypeAmountChange(column: Drawdown, subType: DrawdownSubType, investor, newValue) {
    if (this.getDrawdownModel(subType, investor)['amount'] != newValue) {
      this.getDrawdownModel(subType, investor)['amount'] = newValue;
      this.valueChangeSubject.next({ field: 'amount', amount: newValue, column, investor });
      subType.amount = this.getSubTypeTotalAmount(subType);
      if (subType.allocationType != AllocationTypeEnum.MANUALLY) {
        subType.allocationType = AllocationTypeEnum.MANUALLY;
        console.log(subType.recordByInvestor);
        subType.recordByInvestor.forEach((value, key) => {
          this.investors
            .filter((entry) => entry.investor.id == +key)
            .map((res) => {
              value.amountPercentage = res.stats.commitmentPortion;
              value.stats.commitmentPortion = res.stats.commitmentPortion;
            });
        });
      }
    }
  }

  onSubTypeAmountPercentageChange(column: Drawdown, subType: DrawdownSubType, investor, newValue) {
    if (this.getDrawdownModel(subType, investor)['amountPercentage'] != newValue) {
      this.valueChangeSubject.next({
        field: 'amountPercentage',
        amount: newValue,
        column,
        investor,
        subType,
      });
    }
  }

  checkValidTotalPercentage(subType: DrawdownSubType, investor?, newValue?): boolean {
    let totalPercentage: number = 0;
    Array.from(subType.recordByInvestor.values()).map((entry) => {
      totalPercentage += entry.checked
        ? !isNil(investor) && entry.investor.id == investor.investor.id
          ? newValue
          : entry.amountPercentage
        : 0;
    });
    return totalPercentage <= 100;
  }

  updateStats(statsObj) {
    if (statsObj.field == 'sharesIssued') {
      var statsByInvestor: Drawdown[] = this.columns.slice(0, this.columns.indexOf(statsObj.column) + 1);
      statsByInvestor.forEach((col) => {
        col.stats = [...Array.from(col.statsByInvestor.values())];
        col.drawdownSubTypeList.forEach((subType) => {
          subType.records = [...Array.from(subType.recordByInvestor.values())];
        });
      });
      var statsDto: StatsDto = new StatsDto(
        [...this.investors],
        [...statsByInvestor],
        this.fund.id,
        this.noticeId,
        this.noticeIssueDate,
        !isNil(statsObj.isInputEvent) ? statsObj.isInputEvent : true,
      );
      this.noticeService.getShareholdingStats(statsDto).subscribe((res) => {
        // let col: Drawdown = statsObj.column;
        res.stats.map((stat) => {
          var stats: DrawdownDistributionStats = Object.assign(
            new DrawdownDistributionStats(),
            statsObj.column.statsByInvestor.get(String(stat.investor.id)),
          );
          stats.setShareholdingStats(
            stat.sharesIssued,
            stat.numberOfShares,
            stat.percentageShareholding,
            stat.cumulativeIssuedNbOfShares,
            stat.cumulativeRedeemedNbOfShares,
          );
          statsObj.column.statsByInvestor.set(String(stat.investor.id), stats);
          statsObj.column.statsByInvestor
            .get(String(stat.investor.id))
            .setShareholdingStats(
              stat.sharesIssued,
              stat.numberOfShares,
              stat.percentageShareholding,
              stat.cumulativeIssuedNbOfShares,
              stat.cumulativeRedeemedNbOfShares,
            );
        });
        var statsByInvestor: Drawdown[] = this.columns
          .slice(this.columns.indexOf(statsObj.column) + 1, this.columns.length)
          .filter((col) => col.state.isShareholdingVisible);
        if (statsByInvestor.length != 0) this.updateStats({ field: 'sharesIssued', column: statsByInvestor[0] });
        this.updateDrawdownsDistributions();
      });
    } else if (statsObj.field == 'amount') {
      var statsByInvestor: Drawdown[] = this.columns.slice(this.columns.indexOf(statsObj.column), this.columns.length);
      if (statsByInvestor.length != 0)
        this.updateStats({ field: 'sharesIssued', column: statsByInvestor[0], isInputEvent: false });
      this.updateCumulativeAndStats(this.columns.indexOf(statsObj.column));
    } else {
      if (this.checkValidTotalPercentage(statsObj.subType, statsObj.investor, statsObj.amount)) {
        this.getDrawdownModel(statsObj.subType, statsObj.investor)['amountPercentage'] = statsObj.amount;
        this.getDrawdownModel(statsObj.subType, statsObj.investor)['amount'] =
          (statsObj.subType.amount * statsObj.amount) / 100;
        this.valueChangeSubject.next({
          field: 'amount',
          amount: this.getDrawdownModel(statsObj.subType, statsObj.investor)['amount'],
          column: statsObj.column,
          investor: statsObj.investor,
        });
      } else {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Investors percentage distribution exceeds 100%',
          'Error',
        );
      }
    }
  }

  updateCumulativeStats(drawdown: Drawdown) {
    var drwdwnsObj: any = this.isGlobalByFund() ? this.getCurrentNoticeDrawdowns(drawdown) : null;
    var columns: Drawdown[] = this.isGlobalByFund()
      ? drwdwnsObj.drawdowns
      : this.columns.slice(0, this.columns.indexOf(drawdown) + 1);
    columns.map((col) => {
      col.drawdownSubTypeList.forEach((subType) => {
        subType.records = [...Array.from(subType.recordByInvestor.values())];
      });
    });
    var notice: Notice = this.isGlobalByFund() ? drwdwnsObj.notice : null;
    var statsDto: StatsDto = new StatsDto(
      [],
      [...columns],
      this.fund.id,
      this.isGlobalByFund() && !isNil(notice) ? notice.id : this.noticeId,
      this.isGlobalByFund() && !isNil(notice) ? notice.issueDate : this.noticeIssueDate,
    );
    this.noticeService.getCumulativeStats(statsDto).subscribe((res) => {
      res.stats.map((stat) => {
        var stats: DrawdownDistributionStats = Object.assign(
          new DrawdownDistributionStats(),
          drawdown.statsByInvestor.get(String(stat.investor.id)),
        );
        stats.setCumulativeStats(
          stat.cumulativeDrawdownContribution,
          stat.cumulativeDistribution,
          stat.cumulativeRecallableDistribution,
          stat.cumulativeNonRecallableDistribution,
          stat.cumulativeDividendsDistribution,
        );
        drawdown.statsByInvestor.set(String(stat.investor.id), stats);
      });
      this.updateDrawdownsDistributions();
    });
  }

  getCurrentNoticeDrawdowns(drawdown: Drawdown): any {
    var currentDrawdown: Drawdown = this.drawdowns.filter((entry) => entry.id == drawdown.id)[0];
    var originalDrwdwns: Drawdown[] = this.drawdowns.filter(
      (drwdwn) => drwdwn.notice.id == currentDrawdown.notice.id && drwdwn.orderInNotice <= drawdown.orderInNotice,
    );
    var results: Drawdown[] = [...originalDrwdwns];
    var notice: Notice = results.length != 0 ? results[0].notice : null;
    return { drawdowns: [...results], notice };
  }

  updateStatsCalculation(drawdown: Drawdown) {
    var drwdwnsObj: any = this.isGlobalByFund() ? this.getCurrentNoticeDrawdowns(drawdown) : null;
    var columns: Drawdown[] = this.isGlobalByFund()
      ? drwdwnsObj.drawdowns
      : this.columns.slice(0, this.columns.indexOf(drawdown) + 1);
    columns.map((col) => {
      col.drawdownSubTypeList.forEach((subType) => {
        subType.records = [...Array.from(subType.recordByInvestor.values())];
      });
    });
    var notice: Notice = this.isGlobalByFund() ? drwdwnsObj.notice : null;
    var statsDto: StatsDto = new StatsDto(
      [...this.investors],
      [...columns],
      this.fund.id,
      this.isGlobalByFund() && !isNil(notice) ? notice.id : this.noticeId,
      this.isGlobalByFund() && !isNil(notice) ? notice.issueDate : this.noticeIssueDate,
    );
    this.noticeService.getStats(statsDto).subscribe((res) => {
      res.stats.map((stat) => {
        var stats: DrawdownDistributionStats = Object.assign(
          new DrawdownDistributionStats(),
          drawdown.statsByInvestor.get(String(stat.investor.id)),
        );
        stats.setStats(stat.unfundedCommitment, stat.netCapitalContribution);
        drawdown.statsByInvestor.set(String(stat.investor.id), stats);
      });
    });
    this.updateDrawdownsDistributions();
  }
  updateDrawdownsDistributions() {
    this.noticeService.drawdownsDistributions.next(this.columns);
  }

  getAllocationType(): string {
    return !isNil(this.selectedSubType) && !isNil(this.selectedSubType.allocationType)
      ? ALLOCATION_TYPES.filter((type) => type.value == this.selectedSubType.allocationType)[0].label
      : '';
  }

  removeDrawdownSubType(drawdownSubType, drawdown: Drawdown, subTypeIndex: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this column?').subscribe(() => {
      isNil(drawdownSubType.id)
        ? drawdown.drawdownSubTypeList.splice(subTypeIndex, 1)
        : this.noticeService.removeDrawdownSubType(drawdownSubType.id).subscribe(() => {
            drawdown.drawdownSubTypeList.splice(subTypeIndex, 1);
            if (drawdown.drawdownSubTypeList.length == 0) drawdown.state = new DrawdownDistributionState();
            var statsByInvestor: Drawdown[] = this.columns.slice(
              this.columns.indexOf(drawdown) + 1,
              this.columns.length,
            );
            if (statsByInvestor.length != 0)
              this.updateStats({ field: 'sharesIssued', column: statsByInvestor[0], isInputEvent: false });
            this.updateCumulativeAndStats(this.columns.indexOf(drawdown));
            var nextDrawdownSubTypes: DrawdownSubType[] = drawdown.drawdownSubTypeList.slice(
              subTypeIndex,
              drawdown.drawdownSubTypeList.length,
            );
            nextDrawdownSubTypes.forEach((st) => {
              st.order = st.order - 1;
            });
          });
    });
  }

  removeDrawdown(drawdown, drawdownIndex: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this column?').subscribe(() => {
      isNil(drawdown.id)
        ? this.columns.splice(drawdownIndex, 1)
        : this.noticeService.removeDrawdown(drawdown.id).subscribe(() => {
            this.columns.splice(drawdownIndex, 1);
            var statsByInvestor: Drawdown[] = this.columns.slice(drawdownIndex, this.columns.length);
            if (statsByInvestor.length != 0) this.updateStats({ field: 'sharesIssued', column: statsByInvestor[0] });
            this.updateCumulativeAndStats(drawdownIndex);
            var nextDrawdowns: Drawdown[] = this.columns.slice(drawdownIndex, this.columns.length);
            nextDrawdowns.forEach((column) => {
              column.orderInNotice = column.orderInNotice - 1;
            });
          });
    });
  }

  getSubTypeTotalAmount(subType: DrawdownSubType): number {
    var sum: number = 0;
    subType.recordByInvestor.forEach((entry) => {
      sum += entry.checked ? entry.amount : 0;
    });
    return sum;
  }

  getDrawdownTotalByInvestor(drawdown: Drawdown, investor): number {
    var sum: number = 0;
    drawdown.drawdownSubTypeList.map((subType) => {
      sum += subType.recordByInvestor.get(String(investor.investor.id)).checked
        ? subType.recordByInvestor.get(String(investor.investor.id)).amount
        : 0;
    });
    return sum;
  }
  getDateFromDrawDown(drawdown: Drawdown) {
    return !isNil(drawdown.date) ? new Date(drawdown.date).toLocaleDateString('en-GB') : '';
  }

  canBeRecallable(subType: DrawdownSubType): boolean {
    return !isNil(subType.investorCashflowType) && subType.investorCashflowType.recallable;
  }

  getStatsTotalByField(column: Drawdown, field: string): number {
    return Array.from(column.statsByInvestor.values()).reduce((sum, stat) => sum + stat[field], 0);
  }

  isNotManualAllocationType(subType: DrawdownSubType): boolean {
    return !isNil(subType.allocationType) && subType.allocationType != AllocationTypeEnum.MANUALLY;
  }

  getDrawdownTotals(drawdown: Drawdown): number {
    return drawdown.drawdownSubTypeList.reduce((sum, subType) => sum + this.getSubTypeTotalAmount(subType), 0);
  }

  getSharesIssuedTotals(drawdown: Drawdown): number {
    return this.investors.reduce((sum, investor) => sum + this.getStatModel(drawdown, investor)['sharesIssued'], 0);
  }

  trackByFn(index, item) {
    return isNil(item.id) ? `${item.label}_${index}` : `${item.id}_${index}`;
  }
}
