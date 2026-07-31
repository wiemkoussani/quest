import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { IcApprovalSectionData } from '../../../../models/overview/ic-approval-section-data';
import { AboutDealViewModel, FieldConfigurationShortcut } from 'models-lib';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { OverviewFieldsState } from '../../../../models/overview-fields-state';
import { DealCompanyOverview } from '../../../../models/deal-company-overview';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { MessageService, TreeNode } from 'primeng/api';
import { OverviewParameters } from '../../../../models/overview-parameters';
import { TranslateService } from '@ngx-translate/core';
import { Util, WindowConfigService, WindowService } from 'window-lib';
import { DealCompanyOverviewService } from '../../../../services/deal-company-overview.service';

enum INVESTMENTTYPE {
  COINV = 'COINV',
  INITIALINV = 'INITIALINV',
  CROSSINV = 'CROSSINV',
}
@Component({
  selector: 'app-deal-financial-structure',
  templateUrl: './deal-financial-structure.component.html',
  styleUrls: ['./deal-financial-structure.component.css'],
})
export class DealFinancialStructureComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Input() hasUpdateAccess: boolean = true;
  @Input() overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();
  @Input() currentStatusFieldsConfig: FieldConfigurationShortcut[];

  parameters: OverviewParameters = new OverviewParameters();
  viewModel: AboutDealViewModel = new AboutDealViewModel();
  dealOverview: DealCompanyOverview = new DealCompanyOverview();
  icApprovalTree: TreeNode[] = [];
  configurableFieldsMap = new Map<String, any>();
  configurableIcApprovalsFieldsMap = new Map<String, any>();
  isCoInvForkStatus: boolean = false;
  componentName: any;
  icApprovalSectionNoCoInvestedData: IcApprovalSectionData;
  icApprovalSectionCoInvestedData: Map<number, IcApprovalSectionData> = new Map<number, IcApprovalSectionData>();

  constructor(
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private messageService: MessageService,
    private dealCompanyOverviewService: DealCompanyOverviewService,
  ) {}

  async ngOnInit() {
    await this.getIcApprovalInstrumentTypes();
    this.setInvestmentTypeProperties();
    this.icApprovalSectionNoCoInvestedData = this.getIcApprovalSectionData(false);
    this.data.dealOverview.cofunds.forEach((fund) => {
      this.icApprovalSectionCoInvestedData.set(fund.id, this.getIcApprovalSectionData(true, fund));
    });
  }

  setInvestmentTypeProperties() {
    if (this.dealOverview.investmentType.investmentType == INVESTMENTTYPE.COINV) {
      this.setCoInvestmentProperties();
    } else {
      const header =
        this.dealOverview.investmentType.investmentType == INVESTMENTTYPE.INITIALINV
          ? 'Initial Investment'
          : 'Cross Investment';
      this.setInvestmentProperties(header);
    }
  }
  setCoInvestmentProperties = () => {
    isNil(this.dealOverview.mainInformations.secondInvestmentEntity)
      ? (this.dealOverview.mainInformations.secondInvestmentEntity = {})
      : noop();
    this.viewModel.investmentType = { displayName: 'Co Investment' };
    this.viewModel.icApprovalHeader = `(${this.dealOverview.mainInformations.firstInvestmentEntity.investmentEntity.name})`;
    if (!isNil(this.dealOverview.mainInformations.secondInvestmentEntity.investmentEntity))
      this.viewModel.icApprovalCoHeader = `( Co Investment : ${this.dealOverview.mainInformations.secondInvestmentEntity.investmentEntity.name})`;
  };
  setInvestmentProperties = (investment: string) => {
    this.viewModel.investmentType = { displayName: investment };
    this.viewModel.icApprovalHeader = `(${
      isNil(this.dealOverview.mainInformations.firstInvestmentEntity.investmentEntity)
        ? ''
        : this.dealOverview.mainInformations.firstInvestmentEntity.investmentEntity.name
    })`;
  };

  async getIcApprovalInstrumentTypes() {
    const res = await this.dealCompanyOverviewService.getIcApprovalInstrumentTypes().toPromise();
    this.parameters.icApprovalInstrumentTypes = [...res];
    this.createTreeNode(res);
    this.createConfigurableFieldsMap();
  }

  createConfigurableFieldsMap() {
    this.parameters.icApprovalInstrumentTypes.map((instrumentType) => {
      let conf = this.currentStatusFieldsConfig.find((elt) => elt.label == instrumentType.value);
      let obj = { mandatory: conf.mandatory, displayed: conf.displayed };
      this.configurableFieldsMap.set(instrumentType.value, obj);
      this.configurableIcApprovalsFieldsMap.set(instrumentType.value, obj);
    });
  }
  isCoInvestedDeal() {
    return !isNil(this.dealOverview.investmentType)
      ? this.dealOverview.investmentType.investmentType == 'COINV' && !this.isCoInvForkStatus
      : false;
  }

  showIcApproval() {
    let show = false;
    for (let i = 0; i < this.icApprovalTree.length; i++) {
      let rowNode = this.icApprovalTree[i];
      show =
        show ||
        this.configurableFieldsMap.get(rowNode.data.value)?.displayed ||
        this.configurableFieldsMap.get(rowNode.parent?.data.value)?.displayed;
    }
    return this.overviewFieldsState['icApproval'].displayed || show;
  }

  createTreeNode(instrumentTyes: any[]) {
    this.icApprovalTree = [];
    instrumentTyes.map((instrument) => {
      let icApprovalFstLevel: any;
      icApprovalFstLevel = { data: {}, children: [], selectable: true };
      icApprovalFstLevel.data = instrument;
      icApprovalFstLevel.data.level = 1;
      icApprovalFstLevel.children = [];
      if (!isNil(instrument.subInstrumentType) && instrument.subInstrumentType.length > 0) {
        instrument.subInstrumentType.map((scdIcApproval) => {
          let icApprovalSdLevel: any;
          icApprovalSdLevel = { data: {}, children: [], selectable: false };
          icApprovalSdLevel.data = scdIcApproval;
          icApprovalSdLevel.data.level = 2;
          icApprovalFstLevel.children.push(icApprovalSdLevel);
        });
      }
      this.icApprovalTree.push(icApprovalFstLevel);
      console.log('*******  icApprovalTree  ************', this.icApprovalTree);
    });
  }
  getIcApprovalSectionData(isCoIcApproval: boolean, fund?: any): IcApprovalSectionData {
    let icApprovalSectionData = new IcApprovalSectionData();
    icApprovalSectionData.dealId = this.dealOverview.id;
    icApprovalSectionData.companyId = this.dealOverview.companyProfile.company.id;
    icApprovalSectionData.fund = fund;
    icApprovalSectionData.overviewIcApproval = Util.copy(this.dealOverview.overviewIcApproval);
    if (fund != null) {
      icApprovalSectionData.overviewIcApproval.icApprovals =
        icApprovalSectionData.overviewIcApproval.icApprovals.filter(
          (icApproval) => icApproval.fund?.id == fund.id || !icApproval.coIcApproval,
        );
    }
    icApprovalSectionData.overviewFieldsState = this.overviewFieldsState;
    icApprovalSectionData.icApprovalInstrumentTypes = this.parameters.icApprovalInstrumentTypes;
    icApprovalSectionData.configurableFieldsMap = this.configurableFieldsMap;
    icApprovalSectionData.icApprovalTree = this.icApprovalTree;
    icApprovalSectionData.isCoIcApproval = isCoIcApproval;
    icApprovalSectionData.exchangeRate = this.dealOverview.mainInformations.exchangeRate;
    icApprovalSectionData.readOnly = this.data.readOnly;
    icApprovalSectionData.isReadOnlyAccessRights = this.data.isReadOnlyAccessRights;
    icApprovalSectionData.field = this.data.field;
    return icApprovalSectionData;
  }

  updateDealOverview(data) {
    let overviewIcApprovalCopy = Util.copy(data.overviewIcApproval);
    let fundId = data?.fund?.id;
    overviewIcApprovalCopy.icApprovals.push(
      ...this.dealOverview.overviewIcApproval.icApprovals.filter(
        (icApproval) => icApproval.fund?.id != fundId && icApproval.coIcApproval,
      ),
    );
    this.dealOverview.overviewIcApproval = overviewIcApprovalCopy;
    this.dataChangeEvent.emit(this.dealOverview);
  }
}
