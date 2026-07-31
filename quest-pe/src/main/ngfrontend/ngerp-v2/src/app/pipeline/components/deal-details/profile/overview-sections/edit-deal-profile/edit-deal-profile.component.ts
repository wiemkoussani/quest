import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import {
  CustomFieldSet,
  CustomForm,
  CustomTabView,
  EntityEnum,
  FieldConfigurationShortcut,
  NotificationStatusEnum,
  NotificationTypeEnum,
  OverviewFieldsConfigurationsMap,
  SubmittedForm,
  WindowDisplayConfiguration,
} from 'models-lib';
import { MessageService } from 'primeng/api';
import { OverviewParameters } from 'src/app/pipeline/models/overview-parameters';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { isNil } from 'lodash';
import { Util } from 'window-lib';
import { FormBuilderService } from '../../../../../../custom-form/services/form-builder.service';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';
import { DealCompanyOverview } from '../../../../../models/deal-company-overview';
import { DealOverviewIndicatorsDialogComponent } from '../../deal-overview-indicators-dialog/deal-overview-indicators-dialog.component';
import { OverviewFieldsUtilComponent } from '../../overview-fields/overview-fields-util/overview-fields-util.component';

@Component({
  selector: 'app-edit-deal-profile',
  templateUrl: './edit-deal-profile.component.html',
  styleUrls: ['./edit-deal-profile.component.css'],
})
export class EditDealProfileComponent extends OverviewFieldsUtilComponent implements OnInit {
  @ViewChild('overview') overviewComponent: DealOverviewIndicatorsDialogComponent;

  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  parameters: OverviewParameters = new OverviewParameters();
  hasUpdateAccess: boolean = true;
  validCustomDealInfo: boolean = true;
  customDealInfoConfig = new Map<number, FieldConfigurationShortcut>();
  translateData: any;
  validCustomFields: boolean = true;
  customDealOverviewsConfigMap = new Map<number, FieldConfigurationShortcut>();
  dealOverview: DealCompanyOverview = new DealCompanyOverview();
  dealOverviewFormLoaded: boolean = false;
  customTabView: CustomTabView;
  isGptLoading: boolean = false;
  dealAiAnalysis: any = null;
  invalidCountryOfOperationPercentage: boolean = false;

  constructor(
    public globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public overviewService: OverviewService,
    public searchService: SearchService,
    public messageService: MessageService,
    private translateService: TranslateService,
    private dealCompanyOverviewService: DealCompanyOverviewService,
    public parameterStorageService: ParameterStorageService,
    private formBuilderService: FormBuilderService,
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
    this.dealOverview = Util.copy(this.data?.dealOverview);
    this.isMainInformtions = true;
    this.getParameters();
    this.extractData();
    this.customDealInfoConfig = this.data.customDealInfoConfig;
    this.getCustomDealInfo(this.dealId);
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;

    this.getCustomDealOverviewsForm();
  }

  async saveDealProfile() {
    this.submitted = true;
    let validateCountryOfOperation = true;
    if (
      this.isMandatoryField('countriesOfOperations') &&
      !isNil(this.overviewFieldsKeysConfiguration.get('countriesOfOperations')) &&
      this.data?.keys[this.overviewFieldsKeysConfiguration.get('countriesOfOperations')]
    ) {
      validateCountryOfOperation =
        !isNil(this.companyProfile['countriesOfOperations']) && this.companyProfile['countriesOfOperations'].length > 0;
    }
    validateCountryOfOperation = validateCountryOfOperation && !this.invalidCountryOfOperationPercentage;
    if (
      !this.validCustomDealInfo ||
      !this.validCustomFields ||
      this.invalidDealInfoSave ||
      !this.validateDealInfo() ||
      !this.validateIndicatorsBox() ||
      !validateCountryOfOperation
    )
      return;

    let overview = await this.overviewComponent.getOverview();
    if (overview == null) {
      return;
    }
    try {
      await this.overviewService.saveDealInfo(this.companyId, this.dealId, this.dealInfo).toPromise();
      await this.overviewService.saveOverviewMainInformation(this.dealId, this.mainInformations).toPromise();
      await this.overviewService.saveOverviewCompanyProfile(this.dealId, this.companyProfile).toPromise();
      await this.dealOverviewService.saveOverviewIndicators(overview).toPromise();
      await this.saveCustomFields();
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Save,
        EntityEnum.DEAL,
      );
      this.dealOverview.dealInfo = this.dealInfo;
      this.dealOverview.mainInformations = this.mainInformations;
      this.dealOverview.companyProfile = this.companyProfile;
      let data = { dealOverview: this.dealOverview, deal: overview };
      this.dataChangeEvent.emit(data);
    } catch (e) {
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Error,
        NotificationTypeEnum.Save,
        EntityEnum.DEAL,
      );
    }
  }

  async saveCustomFields() {
    this.submitted = true;
    if (!this.validCustomFields) return;

    if (!this.dealOverview.submittedForm) {
      this.dealOverview.submittedForm = new SubmittedForm();
    }
    await this.overviewService
      .saveoverviewCustomFields(this.dealOverview.id, this.dealOverview.submittedForm)
      .toPromise();
  }
  updateDealShortcut() {
    this.overviewComponent.dealShortcut.firstInvestmentEntity = this.mainInformations.firstInvestmentEntity;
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
    return this.data != null ? this.data.dealId : null;
  }
  getDealOverviewId() {
    return this.dealOverview != null ? this.dealOverview.id : null;
  }
  getCustomDealOverviewsForm() {
    this.formBuilderService
      .getFormByCustomTabViewId(this.customTabView.id, this.dealOverview.id)
      .subscribe((res: CustomForm) => {
        if (res) {
          const customDealOverviewsFieldsetsList: CustomFieldSet[] = res.fieldSets;
          customDealOverviewsFieldsetsList.forEach((fieldset) => {
            fieldset.fields.forEach((dealOverview) => {
              const dealOverviewConfig = this.data.currentStatusFieldsConfig.find(
                (config) => config.overviewId === dealOverview.relatedOverviewField.id,
              );
              this.customDealOverviewsConfigMap.set(dealOverview.id, dealOverviewConfig);
            });
          });
          this.dealOverviewFormLoaded = true;
        }
      });
  }

  buildData(data: any, isCo: boolean) {
    return { ...(data || {}), isCoInvestedDeal: isCo };
  }
}
