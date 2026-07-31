import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { Document, OverviewFieldsConfigurationsMap, WindowDisplayConfiguration } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CompanyService } from 'src/app/company/services/company.service';
import { OverviewParameters } from 'src/app/pipeline/models/overview-parameters';
import { CompanyProfileState } from 'src/app/pipeline/models/overview/company-profile-state';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { OverviewCompanyProfileSectionsStatus } from '../../../../../models/overview/overview-company-profile-sections-status';
import { OverviewFieldsUtilComponent } from '../../overview-fields/overview-fields-util/overview-fields-util.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { CONFIG } from '../../../../../../../environments/overviewFieldsConfig';
import { OverviewFieldsUtilService } from 'utils-lib';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-company-profile',
  templateUrl: './edit-company-profile.component.html',
  styleUrls: ['./edit-company-profile.component.css'],
})
export class EditCompanyProfileComponent extends OverviewFieldsUtilComponent implements OnInit {
  parameters: OverviewParameters = new OverviewParameters();
  configurableKeyDatesFieldsMap = new Map<String, any>();

  companyLogoPicture: string | ArrayBuffer;
  companyLogoDoc: Document;

  companyProfileState: CompanyProfileState = new CompanyProfileState();
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();

  submitted: boolean = false;
  sectionsStatus: OverviewCompanyProfileSectionsStatus;
  allData: any = {};
  overviewFieldsPropertyToKeysMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
  fieldSetsWithRelatedFields = JSON.parse(JSON.stringify(CONFIG.FieldSetsConfig));
  overviewFieldsDefinition = JSON.parse(JSON.stringify(CONFIG.FieldsConfig));
  constructor(
    public globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public dealOverviewService: DealCompanyOverviewService,
    public overviewService: OverviewService,
    private companyService: CompanyService,
    public searchService: SearchService,
    public parameterStorageService: ParameterStorageService,
    public overviewFieldsUtilService: OverviewFieldsUtilService,
    sharedService: SharedAuditService,
    public renderer: Renderer2,
    public elementRef: ElementRef,
  ) {
    super(
      globalMessageService,
      featureToggleService,
      overviewService,
      dealOverviewService,
      parameterStorageService,
      sharedService,
      renderer,
      elementRef,
    );
  }

  ngOnInit(): void {
    this.isCompanyProfile = true;
    this.extractData();
    this.getParameters();
    this.configurableKeyDatesFieldsMap = this.data.configurableKeyDatesFieldsMap;
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.getCompanyClosingDate();
    this.getCompanyKeyDate();
    this.sectionsStatus = this.getSectionsDisplayStatus();
    this.allData = {
      ...this.data,
      parameters: this.parameters,
      companyLogo: this.companyLogo,
    };
    this.getCompanyProfileFields();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  save() {
    this.saveDealOverview();
  }

  cancel() {
    this.closeEvent.emit();
  }

  getSectionsDisplayStatus() {
    let sectionsStatus = new OverviewCompanyProfileSectionsStatus();
    sectionsStatus.isMainInfoDisplayed = this.overviewFieldsUtilService.isDisplayedFieldsetByVisibilityMatrix(
      'COMPANY_MAIN_INFORMATION',
      'ALL_FIELDS',
      this.overviewFieldsState,
    );
    sectionsStatus.isRegionDisplayed = this.overviewFieldsUtilService.isDisplayedFieldsetByVisibilityMatrix(
      'COMPANY_REGION',
      'ALL_FIELDS',
      this.overviewFieldsState,
    );
    sectionsStatus.isOtherInfoDisplayed =
      this.overviewFieldsUtilService.isDisplayedFieldsetByVisibilityMatrix(
        'COMPANY_OTHER_INFORMATION',
        'ALL_FIELDS',
        this.overviewFieldsState,
      ) || this.companyProfile?.companyProfileparams?.length !== 0;
    sectionsStatus.isActivityDisplayed = this.overviewFieldsUtilService.isDisplayedFieldsetByVisibilityMatrix(
      'COMPANY_ACTIVITY',
      'ALL_FIELDS',
      this.overviewFieldsState,
    );
    sectionsStatus.isDatesDisplayed = this.overviewFieldsUtilService.isDisplayedFieldsetByVisibilityMatrix(
      'COMPANY_DATES',
      'ALL_FIELDS',
      this.overviewFieldsState,
    );
    return sectionsStatus;
  }

  handleCompanyLogo(event) {
    this.companyLogoPicture = event?.croppedImage;
    this.companyLogoDoc = event?.imageDto;
    this.companyProfile.companyLogo = this.companyLogoDoc;
  }
}
