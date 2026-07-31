import { Component, EventEmitter, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { CONFIG } from 'src/environments/overviewFieldsConfig';
import {
  CompanyDetails,
  CompanyKeyDate,
  EnvironmentOverviewFieldsState,
  FieldConfigurationShortcut,
  OverviewFieldsConfigurationsMap,
} from 'models-lib';
import { WindowConfig, WindowConfigService, WindowService } from 'window-lib';
import { CompanyService } from '../../services/company.service';
import { AboutCompanyComponent } from 'company-deal-lib';
import { CustomAboutDealComponent } from '../../../deal/components/custom-about-deal/custom-about-deal.component';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { LARGE } from 'utils-lib';

@Component({
  selector: 'app-custom-about-company',
  templateUrl: './custom-about-company.component.html',
  styleUrls: ['./custom-about-company.component.css'],
})
export class CustomAboutCompanyComponent implements OnInit {
  data: any = {};

  @ViewChild(AboutCompanyComponent) aboutCompanyComponent: AboutCompanyComponent;
  @ViewChild('aboutCompany', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  overviewFieldsConfig: any = CONFIG.FieldSetsConfig;
  fieldSetsWithRelatedFields: any = {};
  overviewFieldsKeysConfiguration: Map<string, string>;
  overviewFieldsState: EnvironmentOverviewFieldsState = new EnvironmentOverviewFieldsState();
  overviewFieldsByEnv: any[];
  currentEnvFieldsConfig: FieldConfigurationShortcut[];
  customAboutCompanyConfigMap = new Map<number, FieldConfigurationShortcut>();
  displayProceedToDealBtn = true;

  companyKeyDates: CompanyKeyDate[] = [];
  companyProfileKeys: any = {};
  companyProfile: any;
  submitted: boolean;
  configurableKeyDatesFieldsMap = new Map<String, any>();
  invalidCompanyProfileSave: any = {
    invalidFRCompanyDescription: false,
    validSectorsPer: true,
    isDuplicateShortName: false,
  };

  constructor(
    private companyService: CompanyService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
  ) {
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
    this.fieldSetsWithRelatedFields = JSON.parse(JSON.stringify(this.overviewFieldsConfig));
  }

  get combinedData(): any {
    return {
      deal: this.data?.deal ?? {},
      // editCompanyProfileMode: true,
      company: this.data?.company ?? new CompanyDetails(),
      data: {},
      countriesOfOperations: {},
      fieldSetsWithRelatedFields: this.fieldSetsWithRelatedFields,
      isFillMandatoryMode: false,
      isEditable: this.data?.isEditable ?? false,
      displayProceedToDealBtn: this.data?.displayProceedToDealBtn ?? false,
      isRevalidation: this.data?.isRevalidation ?? false,
      isEditCompany: this.data?.isEditCompany ?? false,
      fromTaskOpportunity: false,
    };
  }

  procceedToCreateDeal() {
    this.aboutCompanyComponent.submitted = true;
    this.aboutCompanyComponent.state.submitted = true;
    if (this.aboutCompanyComponent.mainInformation) this.aboutCompanyComponent.mainInformation.state.submitted = true;
    if (this.aboutCompanyComponent.region) this.aboutCompanyComponent.region.state.submitted = true;
    this.aboutCompanyComponent.formRenderer1?.validSave();
    this.aboutCompanyComponent.formRenderer2?.validSave();
    this.aboutCompanyComponent.formRenderer3?.validSave();
    this.aboutCompanyComponent.formRenderer4?.validSave();
    this.aboutCompanyComponent.formRenderer5?.validSave();
    this.aboutCompanyComponent.getCompanyProfileFields();
    this.aboutCompanyComponent.state.submitted = true;
    this.aboutCompanyComponent.extractCompanyKeyDates();
    if (
      (this.aboutCompanyComponent.mainInformation &&
        this.aboutCompanyComponent.mainInformation.state.isDuplicatedCompanyName) ||
      (this.aboutCompanyComponent.mainInformation &&
        this.aboutCompanyComponent.mainInformation.state.isDuplicatedShortName) ||
      this.aboutCompanyComponent.isDuplicatedCompanyId
    ) {
      return;
    }
    if (!this.aboutCompanyComponent.validateCompanyProfile()) {
      return;
    }
    if (!this.aboutCompanyComponent.validCustomFields) {
      return;
    }

    this.aboutCompanyComponent.company.companyOwners = this.aboutCompanyComponent.owners;

    this.companyService
      .checkCompanyNameOrShortNameExistence({
        name: this.aboutCompanyComponent.company.name.toLowerCase(),
        shortName: this.aboutCompanyComponent.company.shortName.toLowerCase(),
      })
      .subscribe((res) => {
        this.aboutCompanyComponent.state.isDuplicateName = res.isDuplicatedName;
        this.aboutCompanyComponent.isDuplicatedShortName = res.isDuplicatedShortName;

        const dealDatas = {
          deal: this.data?.deal ?? {},
          editCompanyProfileMode: true,
          company: this.aboutCompanyComponent.company,
          countriesOfOperations: {},
          fieldSetsWithRelatedFields: this.fieldSetsWithRelatedFields,
          isFillMandatoryMode: false,
          isEditable: true,
          displayProceedToDealBtn: this.data?.displayProceedToDealBtn ?? true,
          isRevalidation: this.data?.isRevalidation ?? false,
          isDisableCompany: true,
        };

        this.windowService
          .openWindow(CustomAboutDealComponent, dealDatas, this.windowConfigService.createConfig(LARGE, 'Add Deal'))
          .then((DealWindow) => {
            DealWindow.onDataChange.subscribe(() => {
              this.dataChangeEvent.emit();
              this.closeEvent.emit();
            });
          });
      });
  }

  ngOnInit(): void {
    this.displayProceedToDealBtn = this.data?.isRevalidation ?? true;
  }
}
