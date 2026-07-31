import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import {
  NotificationStatusEnum,
  FieldConfigurationShortcut,
  OverviewFieldsConfigurationsMap,
  SubmittedForm,
  WindowDisplayConfiguration,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { OverviewParameters } from 'src/app/pipeline/models/overview-parameters';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { WindowConfigService, WindowService } from 'window-lib';
import { SearchDirective } from 'utils-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { TranslateService } from '@ngx-translate/core';
import { OverviewFieldsUtilComponent } from '../../overview-fields/overview-fields-util/overview-fields-util.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-deal-informations',
  templateUrl: './edit-deal-informations.component.html',
  styleUrls: ['./edit-deal-informations.component.css'],
})
export class EditDealInformationsComponent extends OverviewFieldsUtilComponent implements OnInit {
  @ViewChild('schDirective') schDirective: SearchDirective;

  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  parameters: OverviewParameters = new OverviewParameters();

  validCustomDealInfo: boolean = true;
  customDealInfoConfig = new Map<number, FieldConfigurationShortcut>();
  translateData: any;

  constructor(
    public globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public dealOverviewService: DealCompanyOverviewService,
    public overviewService: OverviewService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public searchService: SearchService,
    private translateService: TranslateService,
    private dealCompanyOverviewService: DealCompanyOverviewService,
    public parameterStorageService: ParameterStorageService,
    sharedService: SharedAuditService,
    public renderer: Renderer2,
    public elementRef: ElementRef,
  ) {
    super(
      globalMessageService,
      featureToggleService,
      overviewService,
      dealCompanyOverviewService,
      parameterStorageService,
      sharedService,
      renderer,
      elementRef,
    );
    this.translateService.get('EDIT_DEAL_COMPANY_OVERVIEW').subscribe((res) => (this.translateData = res));
  }

  ngOnInit(): void {
    console.log(this.data);
    this.getParameters();
    this.extractData();
    console.log(this.companySize);
    this.customDealInfoConfig = this.data.customDealInfoConfig;
    this.getCustomDealInfo(this.dealId);
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.configurableKeyDatesFieldsMap = this.data.configurableKeyDatesFieldsMap;
    this.getCompanyKeyDate();
    this.getCompanyProfileFields();
  }

  searchName(event) {
    if (this.parameters.operationTypes.length != 0) {
      this.schDirective.syncSearch(event, this.parameters.operationTypes, 'value');
      this.schDirective.searchResults.push({ value: 'other', type: 'OTHER' });
    }
  }

  save() {
    this.submitted = true;
    if (!this.validCustomDealInfo) return;
    this.saveDealOverview();
  }

  getCustomDealInfo(dealId: number) {
    this.dealCompanyOverviewService.getCustomDealInfo(dealId).subscribe((res) => {
      if (res) {
        this.dealInfo.customDealInfo = res;
      } else {
        this.dealInfo.customDealInfo = new SubmittedForm();
      }
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  getDealId() {
    this.data != null ? this.data.dealId : null;
  }
}
