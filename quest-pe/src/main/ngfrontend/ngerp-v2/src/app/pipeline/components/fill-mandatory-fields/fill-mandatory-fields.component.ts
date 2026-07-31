import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { WorkflowMondatoryFieldsService } from '../../services/workflow-mondatory-fields.service';
import { OverviewFieldsetEnum, OverviewFieldsConfigurationsMap, TaskFormFields, AboutDealParameters } from 'models-lib';
import { isNil } from 'lodash';
import { OverviewService } from '../../services/overview.service';
import { CONFIG } from '../../../../environments/overviewFieldsConfig';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { CustomAboutDealComponent } from '../deal-details/profile/custom-about-deal/custom-about-deal.component';
import { EditCompanyDetailsComponent } from '../../../company/components/edit-company-details/edit-company-details.component';
import { FillMandatoryAboutCompanyFieldsComponent } from '../fill-mandatory-about-company-fields/fill-mandatory-about-company-fields.component';
import { PipelineService } from '../../services/pipeline.service';

@Component({
  selector: 'app-fill-mandatory-fields',
  templateUrl: './fill-mandatory-fields.component.html',
  styleUrls: ['./fill-mandatory-fields.component.css'],
})
export class FillMandatoryFieldsComponent implements OnInit {
  @Input() data;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @ViewChild('AboutDeal', { read: ViewContainerRef, static: true }) aboutDealContainerRef: ViewContainerRef;
  @ViewChild('AboutTheCompany', { read: ViewContainerRef, static: true }) aboutTheCompanyContainer: ViewContainerRef;

  customAboutDealComponent: CustomAboutDealComponent;
  fillMandatoryAboutCompanyFieldsComponent: FillMandatoryAboutCompanyFieldsComponent;
  //editCompanyDetailsComponent: EditCompanyDetailsComponent;
  taskFormFields: TaskFormFields;

  parameters: any;
  dealAndCompanyUnfilledKeys = [];
  dealUnfilledKeys: any = {};
  companyUnfilledKeys: any = {};
  hasDealFields = false;
  hasCompanyFields = false;
  relatedTaskId: number;
  deal: any;
  dealUpdated: boolean = false;
  companyUpdated: boolean = false;
  iCAproval: any = [];
  subICApproval: any = [];
  dynamicCompanyKeyDate: any = [];
  dynamicDealMainTerm: any = [];
  customKeyFigureFields: any = [];
  customOtherDealInfoFields: any = [];
  customValuationAtEntryFields: any = [];
  customDealOverviewFields: any = [];
  overviewFieldsConfig: any = CONFIG.FieldSetsConfig;
  overviewFieldsDefinition = JSON.parse(JSON.stringify(CONFIG.FieldsConfig));
  fieldSetsWithRelatedFields: any = {};
  fieldsSubsets: any = [];
  fieldsSets: any = [];
  aboutDealParameters: AboutDealParameters;

  overviewFieldsKeysConfiguration: Map<string, string>;

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private workflowMondatoryFieldsService: WorkflowMondatoryFieldsService,
    private piplineService: PipelineService,
    private overviewService?: OverviewService,
    public featureToggleService?: FeatureToggleService,
  ) {
    this.workflowMondatoryFieldsService.getFillingDealAndcompanyMondatryFieldsParameters().subscribe((params) => {
      this.parameters = params;
    });
    this.fieldsSets = Object.keys(OverviewFieldsetEnum);
    this.fieldsSubsets = this.overviewService.getFieldsSubsets();
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.fieldSetsWithRelatedFields = JSON.parse(JSON.stringify(this.overviewFieldsConfig));
  }

  async ngOnInit() {
    this.setdata(this.data);
    this.aboutDealParameters = await this.piplineService.getAboutDealParameters().toPromise();
    this.generateKeys().then(() => {
      this.createAboutDealComponent();
      this.createAboutCompanyComponent();
    });
  }

  updateFieldSetsWithUnfilledFields() {
    this.fieldsSets.forEach((fieldSet) => {
      this.fieldsSubsets.forEach((fieldsSubset) => {
        this.overviewFieldsKeysConfiguration.forEach((key, value) => {
          if (
            !isNil(this.fieldSetsWithRelatedFields[fieldSet]) &&
            !isNil(this.fieldSetsWithRelatedFields[fieldSet][fieldsSubset]) &&
            this.fieldSetsWithRelatedFields[fieldSet][fieldsSubset][key] &&
            isNil(this.dealUnfilledKeys[key]) &&
            isNil(this.companyUnfilledKeys[key])
          ) {
            this.fieldSetsWithRelatedFields[fieldSet][fieldsSubset][key] = false;
          }
        });
      });
    });
  }

  setdata(windowData: any) {
    console.log(windowData);

    this.deal = windowData.dealDetails;
    this.dealAndCompanyUnfilledKeys = windowData.unFilledList;
    this.iCAproval = windowData.iCAproval;
    this.subICApproval = windowData.subICApproval;
    this.dynamicCompanyKeyDate = windowData.dynamicCompanyKeyDateDto;
    this.dynamicDealMainTerm = windowData.dynamicDealMainTermDto;
    this.customKeyFigureFields = windowData.customKeyFigureFields;
    this.customOtherDealInfoFields = windowData.customOtherDealInfoFields;
    this.customValuationAtEntryFields = windowData.customValuationAtEntryFields;
    this.customDealOverviewFields = windowData.customDealOverviewFields;
  }

  generateKeys(): Promise<any> {
    if (this.dealAndCompanyUnfilledKeys != null) {
      this.dealAndCompanyUnfilledKeys.map((fullKey) => {
        const scope = fullKey.slice(0, fullKey.indexOf('_'));
        const key = fullKey.slice(fullKey.indexOf('_') + 1);
        if (scope == 'AboutDeal') {
          this.dealUnfilledKeys[key] = true;
        } else if (scope == 'AboutCompany') {
          this.companyUnfilledKeys[key] = true;
        }
      });
    }
    console.log(this.dealUnfilledKeys);
    this.updateFieldSetsWithUnfilledFields();
    this.fieldsSets.forEach((fieldSet) => {
      this.fieldsSubsets.forEach((fieldsSubset) => {
        this.overviewFieldsKeysConfiguration.forEach((key, value) => {
          if (
            !isNil(this.fieldSetsWithRelatedFields[fieldSet]) &&
            !isNil(this.fieldSetsWithRelatedFields[fieldSet][fieldsSubset]) &&
            this.fieldSetsWithRelatedFields[fieldSet][fieldsSubset][key] &&
            (this.dealUnfilledKeys[key] ||
              (this.companyUnfilledKeys[key] &&
                ((this.overviewFieldsDefinition[key] != undefined &&
                  this.overviewFieldsDefinition[key].visibilityKey != null &&
                  this.featureToggleService.isVisible(this.overviewFieldsDefinition[key].visibilityKey) == true) ||
                  this.overviewFieldsDefinition[key].visibilityKey == null)))
          ) {
            const fieldSetScope = fieldSet.slice(0, fieldSet.indexOf('_'));
            const subFieldSetScope = fieldsSubset.slice(0, fieldsSubset.indexOf('_'));

            if (fieldSetScope == 'COMPANY' || subFieldSetScope == 'COMPANY') {
              this.hasCompanyFields = true;
            } else if (fieldSetScope == 'DEAL' || subFieldSetScope == 'DEAL') {
              this.hasDealFields = true;
            }
          }
        });
      });
    });
    if (this.dynamicDealMainTerm && this.dynamicDealMainTerm.length > 0) {
      this.hasDealFields = true;
    }
    if (this.dynamicCompanyKeyDate && this.dynamicCompanyKeyDate.length > 0) {
      this.hasCompanyFields = true;
    }
    if ((this.iCAproval && this.iCAproval.length > 0) || (this.subICApproval && this.subICApproval.length > 0)) {
      this.hasDealFields = true;
    }
    if (
      (this.customKeyFigureFields && this.customKeyFigureFields.length > 0) ||
      (this.customValuationAtEntryFields && this.customValuationAtEntryFields.length > 0) ||
      (this.customOtherDealInfoFields && this.customOtherDealInfoFields.length > 0) ||
      (this.customDealOverviewFields && this.customDealOverviewFields.length > 0)
    ) {
      this.hasDealFields = true;
    }
    return new Promise((resolve, reject) => resolve(null));
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  cancel() {
    this.closeEvent.emit();
  }


  createAboutDealComponent() {
    const aboutDealFactory = this.componentFactoryResolver.resolveComponentFactory(CustomAboutDealComponent);
    const customAboutDealComponentRef = this.aboutDealContainerRef.createComponent(aboutDealFactory);
    this.customAboutDealComponent = customAboutDealComponentRef.instance;
    if (!isNil(this.data.company.countriesOfOperations)) {
      this.customAboutDealComponent.data.countriesOfOperations = this.data.company.countriesOfOperations;
    }

    if (!isNil(this.data.relatedTaskId) && !isNil(this.data.company.dropboxLink)) {
      this.data.deal.dropboxLink = this.data.company.dropboxLink;
    }

    if (isNil(this.data.relatedValidationTaskId)) {
      this.customAboutDealComponent.data.deal = this.data.relatedTaskId ? this.data.deal : this.deal;
      this.customAboutDealComponent.data.relatedTaskId = this.data.relatedTaskId;
      this.customAboutDealComponent.data.company = this.data.company;
      this.customAboutDealComponent.data.aboutDealParameters = this.aboutDealParameters;
    } else if (!isNil(this.data.relatedValidationTaskId)) {
      this.customAboutDealComponent.data.relatedValidationTaskId = this.data.relatedValidationTaskId;
      this.customAboutDealComponent.data.deal = this.data.deal;
      this.customAboutDealComponent.data.taskId = this.data.relatedTaskId;
      this.customAboutDealComponent.data.company = this.data.company;
      this.customAboutDealComponent.data.aboutDealParameters = this.aboutDealParameters;
    }
    if (!isNil(this.data.relatedTaskId) && isNil(this.data.relatedValidationTaskId)) {
      this.customAboutDealComponent.data.taskId = this.data.relatedTaskId;
      this.customAboutDealComponent.data.deal = this.data.deal;
      this.customAboutDealComponent.data.company = this.data.company;
      this.customAboutDealComponent.data.aboutDealParameters = this.aboutDealParameters;
    }
    if (!isNil(this.data.viewStepContext)) {
      this.customAboutDealComponent.data.viewMode = true;
      if (!isNil(this.data.deal.countriesOfOperations)) {
        this.customAboutDealComponent.data.countriesOfOperations = this.data.deal.countriesOfOperations;
      }
    }
    this.customAboutDealComponent.data.fieldSetsWithRelatedFields = this.fieldSetsWithRelatedFields;
    this.customAboutDealComponent.data.isFillMandatoryMode = true;
    this.customAboutDealComponent.data.iCAproval = this.iCAproval;
    this.customAboutDealComponent.data.subICApproval = this.subICApproval;
    this.customAboutDealComponent.data.dynamicDealMainTerm = this.dynamicDealMainTerm;
    this.customAboutDealComponent.data.customKeyFigureFields = this.customKeyFigureFields;
    this.customAboutDealComponent.data.customValuationAtEntryFields = this.customValuationAtEntryFields;
    this.customAboutDealComponent.data.customOtherDealInfoFields = this.customOtherDealInfoFields;
    this.customAboutDealComponent.data.customDealOverviewFields = this.customDealOverviewFields;
    this.customAboutDealComponent.updatedDealData.subscribe((res) => {
      this.customAboutDealComponent.data.deal = res;
    });
    this.customAboutDealComponent.updatedCompanyData.subscribe((res) => {
      this.customAboutDealComponent.data.company = res;
      this.fillMandatoryAboutCompanyFieldsComponent.customAboutCompanyComponent.aboutCompanyComponent.company = res;
    });

    this.customAboutDealComponent.dealUpdated.subscribe(() => {
      this.dealUpdated = true;
      if (this.dealUpdated && this.companyUpdated) this.dataChangeEvent.emit('save');
    });
  }

  createAboutCompanyComponent() {
    const aboutTheCompanyFactory = this.componentFactoryResolver.resolveComponentFactory(
      FillMandatoryAboutCompanyFieldsComponent,
    );
    const abouTheCompanyComponent = aboutTheCompanyFactory.create(this.aboutTheCompanyContainer.parentInjector);
    this.fillMandatoryAboutCompanyFieldsComponent = abouTheCompanyComponent.instance;
    if (!isNil(this.data.viewStepContext)) {
      this.fillMandatoryAboutCompanyFieldsComponent.data.viewMode = true;
    }
    if (!isNil(this.data.company.countriesOfOperations)) {
      this.fillMandatoryAboutCompanyFieldsComponent.data.countriesOfOperations =
        this.data.company.countriesOfOperations;
    }
    if (!isNil(this.data.relatedTaskId))
      this.fillMandatoryAboutCompanyFieldsComponent.data.taskId = this.data.relatedTaskId;
    if (isNil(this.data.relatedValidationTaskId)) {
      this.fillMandatoryAboutCompanyFieldsComponent.data.deal = !isNil(this.data.deal)
        ? this.data.deal
        : this.data.dealDetails;
      this.fillMandatoryAboutCompanyFieldsComponent.data.company = this.data.company;
      this.fillMandatoryAboutCompanyFieldsComponent.data.aboutDealParameters = this.aboutDealParameters;
      this.fillMandatoryAboutCompanyFieldsComponent.data.isEditCompany = true;
    } else if (!isNil(this.data.relatedValidationTaskId)) {
      this.fillMandatoryAboutCompanyFieldsComponent.data.relatedValidationTaskId = this.data.relatedValidationTaskId;
      this.fillMandatoryAboutCompanyFieldsComponent.data.deal = !isNil(this.data.deal)
        ? this.data.deal
        : this.data.dealDetails;
      this.fillMandatoryAboutCompanyFieldsComponent.data.company = this.data.company;
      this.fillMandatoryAboutCompanyFieldsComponent.data.aboutDealParameters = this.aboutDealParameters;
    }
    if (!isNil(this.data.isCalledByFillMandatoryFieldsFromTaskComponent)) {
      this.fillMandatoryAboutCompanyFieldsComponent.data.isCalledByFillMandatoryFieldsFromTaskComponent =
        this.data.isCalledByFillMandatoryFieldsFromTaskComponent;
    }
    this.fillMandatoryAboutCompanyFieldsComponent.data.isFillMandatoryMode = true;
    this.fillMandatoryAboutCompanyFieldsComponent.data.fromTaskOpportunity = false;
    this.fillMandatoryAboutCompanyFieldsComponent.data.editCompanyProfileMode = false;
    this.fillMandatoryAboutCompanyFieldsComponent.data.fieldSetsWithRelatedFields = this.fieldSetsWithRelatedFields;
    this.fillMandatoryAboutCompanyFieldsComponent.data.dynamicCompanyKeyDate = this.dynamicCompanyKeyDate
      ? this.dynamicCompanyKeyDate
      : [];
    this.fillMandatoryAboutCompanyFieldsComponent.data.dealAndCompanyUnfilledKeys = this.dealAndCompanyUnfilledKeys;
    this.fillMandatoryAboutCompanyFieldsComponent.updatedDealData.subscribe((res) => {
      this.customAboutDealComponent.aboutDealComponent.dealDetails = res;
    });
    this.fillMandatoryAboutCompanyFieldsComponent.updatedCompanyData.subscribe((res) => {
      this.customAboutDealComponent.data.company = res;

      this.customAboutDealComponent.aboutDealComponent.dealDetails.company = res;
    });
    this.fillMandatoryAboutCompanyFieldsComponent.companyUpdated.subscribe(() => {
      this.companyUpdated = true;
      if (this.dealUpdated && this.companyUpdated) this.dataChangeEvent.emit('save');
    });

    if (this.data?.viewStepContext != null || this.data?.relatedValidationTaskId != null) {
      this.setComponenentReadOnly(this.fillMandatoryAboutCompanyFieldsComponent.data);
    }

    this.aboutTheCompanyContainer.insert(abouTheCompanyComponent.hostView);
  }

  updateTaskIcApprovals() {
    this.customAboutDealComponent.updateTaskIcApprovls();
  }

  saveDealAndCompany(): any {
    if (!isNil(this.data.relatedTaskId)) {
      if (
        !isNil(this.fillMandatoryAboutCompanyFieldsComponent.customAboutCompanyComponent) &&
        !isNil(
          this.fillMandatoryAboutCompanyFieldsComponent.customAboutCompanyComponent.aboutCompanyComponent,
        ) &&
        this.fillMandatoryAboutCompanyFieldsComponent.customAboutCompanyComponent.aboutCompanyComponent
          .isDuplicatedCompanyId
      )
        return;
      this.taskFormFields = new TaskFormFields();
      this.taskFormFields.dealDetails = this.customAboutDealComponent.saveDealTask();
      this.taskFormFields.companyDetails = this.fillMandatoryAboutCompanyFieldsComponent.saveCompanyTask();
      return { taskFormFields: this.taskFormFields, relatedTaskId: this.data.relatedTaskId };
    }
    this.saveMandatoryFieldsNotTaskRelated();
  }
  async saveMandatoryFieldsNotTaskRelated() {
    await this.fillMandatoryAboutCompanyFieldsComponent.saveCompany();
    this.customAboutDealComponent.saveDeal();
    this.closeEvent.emit();
  }
  setComponenentReadOnly(data) {
    if (!this.data?.readOnly) {
      data.isReadOnlyAccessRights = true;
      data.field = 'company';
    }
  }
}
