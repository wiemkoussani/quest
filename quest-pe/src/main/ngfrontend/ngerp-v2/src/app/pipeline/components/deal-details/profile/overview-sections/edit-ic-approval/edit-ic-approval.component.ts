import {
  AfterViewChecked,
  AfterViewInit,
  ChangeDetectorRef,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
} from '@angular/core';
import { Table, TableService } from 'primeng/table';
import { DomHandler } from 'primeng/dom';
import { ObjectUtils } from 'primeng/utils';
import { noop } from 'rxjs';
import { IcApproval } from 'src/app/pipeline/models/ic-approval';
import { IcApprovalSectionData } from 'src/app/pipeline/models/overview/ic-approval-section-data';
import { OverviewIcApprovalDto } from 'src/app/pipeline/models/overview/overview-ic-approval';
import { SubIcApproval } from 'src/app/pipeline/models/sub-ic-approval';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { EntityEnum, NotificationStatusEnum, NotificationTypeEnum, Parameter } from 'models-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { isNil } from 'lodash';
import { Totals } from '../../deal-company-dashboard/deal-company-dashboard.component';
import { TreeNode } from 'primeng/api';
import { GlobalMessageService } from '../../../../../../utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-ic-approval',
  templateUrl: './edit-ic-approval.component.html',
  styleUrls: ['./edit-ic-approval.component.css'],
  providers: [Table, ObjectUtils, TableService, DomHandler],
})
export class EditIcApprovalComponent extends AuditComponent implements OnInit, AfterViewInit, AfterViewChecked {
  @Input() hasUpdateAccess: boolean = true;
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  overviewIcApproval: OverviewIcApprovalDto = new OverviewIcApprovalDto();

  totalByConfig: Map<string, any> = new Map();
  emptyIcApprovalsFieldsValidationMap = new Map<String, boolean>();
  modelByApprovalInstrumentType: Map<number, IcApproval[]> = new Map();
  icApprovalInstrumentTotals: Totals = new Totals();
  icApprovalColumns: { field: string; header: string; width: string }[];
  submitted: boolean;

  hasAtLeastOneInstrumentFcy: any;
  displayed: boolean = true;
  icApprovalTree: TreeNode[] = [];
  isSaving: boolean = false;
  constructor(
    public featureToggleService: FeatureToggleService,
    public dealOverviewService: DealCompanyOverviewService,
    public overviewService: OverviewService,
    public searchService: SearchService,
    private cd: ChangeDetectorRef,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.totalByConfig.set('Fcy', { firstValue: 'eqFcy', secondValue: 'quasiEqFcy', total: 0 });
    this.totalByConfig.set('Lcy', { firstValue: 'eqLcy', secondValue: 'quasiEqLcy', total: 0 });
    this.totalByConfig.set('CoFcy', { firstValue: 'coInvEqFcy', secondValue: 'coInvQuasiEqFcy', total: 0 });
    this.totalByConfig.set('CoLcy', { firstValue: 'coInvEqLcy', secondValue: 'coInvQuasiEqLcy', total: 0 });
    this.icApprovalColumns = [
      { field: '', header: '', width: '120px' },
      { field: 'AmountInLcy', header: 'Amount In Lcy', width: '150px' },
    ];
  }

  ngOnInit(): void {
    console.log('***data***', this.data);
    this.overviewIcApproval = this.data.overviewIcApproval;
    this.setIcApprovalsColumn();
    this.initializeIcApprovalModels();
    this.calculateIcApprovalTotal();
  }

  ngAfterViewChecked() {
    this.cd.detectChanges();
  }

  ngAfterViewInit() {
    this.icApprovalTree = this.data.icApprovalTree;
    super.ngAfterViewInit();
  }

  setIcApprovalsColumn() {
    this.data.icApprovalInstrumentTypes.map((icApproval) => {
      if (!this.hasAtLeastOneInstrumentFcy && icApproval.hasFcy) {
        this.hasAtLeastOneInstrumentFcy = true;
        this.icApprovalColumns.push({ field: 'AmountInFcy', header: 'Amount In Fcy', width: '150px' });
      }
    });
  }

  initializeIcApprovalModels() {
    this.data.icApprovalInstrumentTypes.map((instrument) => {
      this.modelByApprovalInstrumentType.set(instrument.id, []);
      var icApproval: IcApproval = this.findInDealApprovals(instrument, false);
      var coIcApproval: IcApproval = this.findInDealApprovals(instrument, true);
      this.modelByApprovalInstrumentType.get(instrument.id).push(icApproval, coIcApproval);
    });
  }

  findInDealApprovals(instrument: any, coIcApproval: boolean) {
    var icApprovals: IcApproval;
    icApprovals = this.overviewIcApproval.icApprovals.filter(
      (icApproval: IcApproval) =>
        icApproval.icApprovalInstrumentType != null &&
        icApproval.icApprovalInstrumentType.id == instrument.id &&
        icApproval.coIcApproval == coIcApproval,
    )[0];
    if (isNil(icApprovals)) {
      icApprovals = new IcApproval();
      icApprovals.icApprovalInstrumentType = instrument;
      icApprovals.coIcApproval = coIcApproval;
      icApprovals.fund = this.data.fund;
      instrument.subInstrumentType.map((subIns) => {
        let subIcApproval = new SubIcApproval();
        subIcApproval.subInstrumentType = subIns;
        //subIcApproval.icApprovalInstrumentType = icApprovals;
        icApprovals.subIcApprovals.push(subIcApproval);
      });
    }
    return icApprovals;
  }

  getTotal(operation: string) {
    this.totalByConfig.get(operation).total = this.calculateTotal(
      this.overviewIcApproval[this.totalByConfig.get(operation).firstValue],
      this.overviewIcApproval[this.totalByConfig.get(operation).secondValue],
    );
  }

  calculateTotal = (firstOperator: number, secondOperator: number): number => {
    return (!isNil(firstOperator) ? firstOperator : 0) + (!isNil(secondOperator) ? secondOperator : 0);
  };

  setIcApprovalModelValue(instrument: Parameter, lfcy: number, coIcApproval: boolean, event) {
    console.log(event);
    var icApprovals: IcApproval[] = this.modelByApprovalInstrumentType.get(instrument.id);
    var icApproval = icApprovals.filter((icApproval) => icApproval.coIcApproval == coIcApproval)[0];
    if (this.data.exchangeRate != null && icApproval[lfcy == 0 ? 'lcyValue' : 'fcyValue'] != event) {
      if (event == null) {
        icApproval[lfcy == 0 ? 'fcyValue' : 'lcyValue'] = null;
      } else {
        icApproval[lfcy == 0 ? 'fcyValue' : 'lcyValue'] =
          lfcy == 0 ? event / this.data.exchangeRate : event * this.data.exchangeRate;
      }
    }
    icApproval[lfcy == 0 ? 'lcyValue' : 'fcyValue'] = event;
    this.extractIcApprovals();

    this.calculateIcApprovalTotal();
  }
  getIcApprovalModelValue(instrumentType: Parameter, coIcApproval: boolean, lfcy: number) {
    let value: number = null;
    this.overviewIcApproval.icApprovals
      .filter(
        (icApproval) =>
          icApproval.icApprovalInstrumentType != null &&
          icApproval.icApprovalInstrumentType.id == instrumentType.id &&
          icApproval.coIcApproval == coIcApproval,
      )
      .map((targetApproval) => {
        value = lfcy == 0 ? targetApproval.lcyValue : targetApproval.fcyValue;
      });
    return value;
  }
  updateIcApprovalModelValue(instrument: Parameter, coIcApproval, lfcy: number): any {
    var icApprovals: IcApproval[] = this.modelByApprovalInstrumentType.get(instrument.id);
    var icApproval = icApprovals.filter((icApproval) => icApproval.coIcApproval == coIcApproval)[0];
    var rslt = 0;
    icApproval.subIcApprovals.map((subApp) => {
      rslt += subApp[lfcy == 0 ? 'lcyValue' : 'fcyValue'];
    });
    icApproval[lfcy == 0 ? 'lcyValue' : 'fcyValue'] = rslt;
    this.calculateIcApprovalTotal();
  }

  getSubIcApprovalModelValue(subInstrumentType: Parameter, instrumentType: any, coIcApproval, lfcy: number) {
    var icApproval = this.modelByApprovalInstrumentType
      .get(instrumentType.id)
      .filter((icApproval) => icApproval.coIcApproval == coIcApproval)[0];
    return icApproval.subIcApprovals.filter(
      (subApproval) => subApproval.subInstrumentType.id == subInstrumentType.id,
    )[0][lfcy == 0 ? 'lcyValue' : 'fcyValue'];
  }
  setSubIcApprovalModelValue(
    subInstrumentType: Parameter,
    instrument: any,
    lfcy: number,
    coIcApproval: boolean,
    event,
  ) {
    var icApproval = this.modelByApprovalInstrumentType
      .get(instrument.id)
      .filter((icApproval) => icApproval.coIcApproval == coIcApproval)[0];
    var subInst: SubIcApproval = icApproval.subIcApprovals.filter(
      (subApproval) => subApproval.subInstrumentType.id == subInstrumentType.id,
    )[0];
    subInst[lfcy == 0 ? 'lcyValue' : 'fcyValue'] = event;
  }

  extractIcApprovals() {
    this.overviewIcApproval.icApprovals = [];
    Array.from(this.modelByApprovalInstrumentType.values()).map((approvalsByInstrument: IcApproval[]) => {
      approvalsByInstrument.map((icApproval) => {
        if (!isNil(icApproval.id) || !isNil(icApproval.fcyValue) || !isNil(icApproval.lcyValue))
          this.overviewIcApproval.icApprovals.push(icApproval);
      });
    });
  }

  calculateIcApprovalTotal() {
    this.icApprovalInstrumentTotals = new Totals();
    this.overviewIcApproval.icApprovals.map((icApproval) => {
      if (icApproval.coIcApproval) {
        icApproval.lcyValue == null ? (icApproval.lcyValue = 0) : noop;
        this.icApprovalInstrumentTotals.coLcyTotal += icApproval.lcyValue;
        icApproval.fcyValue == null ? (icApproval.fcyValue = 0) : noop;
        icApproval.icApprovalInstrumentType.hasFcy
          ? (this.icApprovalInstrumentTotals.coFcyTotal += icApproval.fcyValue)
          : noop();
      } else {
        icApproval.icApprovalInstrumentType.hasFcy
          ? !isNil(icApproval.fcyValue)
            ? (this.icApprovalInstrumentTotals.fcyTotal += icApproval.fcyValue)
            : noop()
          : noop();
        this.icApprovalInstrumentTotals.lcyTotal += icApproval.lcyValue;
      }
    });
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  validateIcApproval = () => {
    let isValid: boolean = true;
    this.data.icApprovalInstrumentTypes.map((instrumentType) => {
      if (this.isMandatoryField(instrumentType.value)) {
        isValid = isValid && this.modelByApprovalInstrumentType.get(instrumentType.id)[0].lcyValue !== null;
        if (instrumentType.hasFcy)
          isValid = isValid && this.modelByApprovalInstrumentType.get(instrumentType.id)[0].fcyValue !== null;
      }
    });
    return isValid;
  };
  isMandatoryField(field) {
    return this.data.configurableFieldsMap.get(field).displayed && this.data.configurableFieldsMap.get(field).mandatory;
  }

  save() {
    if (this.isSaving) {
      return;
    }
    if (!this.validateIcApproval()) {
      return;
    }
    this.isSaving = true;
    this.overviewService.saveOverviewIcApproval(this.data.dealId, this.overviewIcApproval).subscribe(
      (res) => {
        this.isSaving = false;
        this.dataChangeEvent.emit({ fund: this.data?.fund, overviewIcApproval: res });
        this.overviewIcApproval = res;
        this.closeEvent.emit();
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.DEAL,
        );
      },
      (error) => {
        this.isSaving = false;
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.DEAL,
        );
      },
    );
  }

  cancel() {
    this.closeEvent.emit();
  }
}
