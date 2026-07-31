import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { ParametersService } from 'src/app/parameters/services/parameters.service';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import {
  CustomFieldTypeEnum,
  CustomForm,
  OverviewFieldRelatedFieldSetEnum,
  OverviewFieldsConfigurationsMap,
} from 'models-lib';
import { isNil } from 'lodash';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { FormBuilderService } from '../../../../custom-form/services/form-builder.service';
import { CONFIG } from '../../../../../environments/overviewFieldsConfig';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-edit-mondatory',
  templateUrl: './edit-mondatory.component.html',
  styleUrls: ['./edit-mondatory.component.css'],
})
export class EditMondatoryComponent implements OnInit {
  data: any;

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  @ViewChild('dealFieldsContainerRef', {
    read: ViewContainerRef,
    static: true,
  })
  dealFieldsContainerRef: ViewContainerRef;
  @ViewChild('companyFieldsContainerRef', {
    read: ViewContainerRef,
    static: true,
  })
  companyFieldsContainerRef: ViewContainerRef;

  overviewFields: any[] = [];
  aboutDealSections: any[] = [];
  aboutCompanySections: any[] = [];
  selectedDynamicICApproval: number[] = [];
  icApproval: any = [];
  selectedDynamicDealMainTerm: any[] = [];
  selectedDynamicCompanyKeyDates: any[] = [];
  selectedCustomKeyFigures: any[] = [];
  selectedCustomValuationAtEntry: any[] = [];
  selectedCustomOtherDealInfo: any[] = [];
  selectedCustomDealOverview: any[] = [];

  fieldLabelToPropertyMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
  fieldPropertyToKeyMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
  overviewFieldsConfig: any = CONFIG;
  overviewFieldsDefinition = JSON.parse(JSON.stringify(CONFIG.FieldsConfig));

  constructor(
    private cfr: ComponentFactoryResolver,
    private translate: TranslateService,
    public featureToggleService: FeatureToggleService,
    private dealCompanyOverviewService: DealCompanyOverviewService,
    private parameterService: ParametersService,
    private formBuilderService: FormBuilderService,
    private translateService: TranslateService,
    private languageService: LanguageService,
  ) {}
  get lang(): string {
    return this.languageService.lang;
  }
  ngOnInit() {
    if (!isNil(this.data) && !isNil(this.data.destination)) {
      this.selectedDynamicICApproval = this.data.dynamicICApprovalMandatoryFields.concat(
        this.data.dynamicSubICApprovalMandatoryFields,
      );
      this.selectedDynamicDealMainTerm = this.data.dynamicDealMainTermMandatoryFields;
      this.selectedDynamicCompanyKeyDates = this.data.dynamicCompanyKeyDatesMandatoryFields;
      this.selectedCustomKeyFigures = this.data.customKeyFigureFields;
      this.selectedCustomValuationAtEntry = this.data.customValuationAtEntryFields;
      this.selectedCustomOtherDealInfo = this.data.customOtherDealInfoFields;
      this.selectedCustomDealOverview = this.data.customDealOverviewFields;
      this.parameterService.getAllOverViewFields(this.data.destination.id).subscribe((res) => {
        this.overviewFields = res.overviewFieldsDtos;
        this.getAboutDealMandatoryFieldsSection();
        this.getAboutCompanyMandatoryFieldsSection();
        this.aboutDealSections.map((section) =>
          section.fields
            .filter((field) => this.data.mandatoryFields.indexOf(field.key) >= 0)
            .map((field) => (field.mandatory = true)),
        );
        this.aboutCompanySections.map((section) =>
          section.fields
            .filter((field) => this.data.mandatoryFields.indexOf(field.key) >= 0)
            .map((field) => (field.mandatory = true)),
        );
        this.prepareFields(res);
      });
    } else {
      if (!isNil(this.data)) {
        this.selectedDynamicICApproval = this.data.dynamicICApprovalMandatoryFields.concat(
          this.data.dynamicSubICApprovalMandatoryFields,
        );
        this.selectedDynamicDealMainTerm = this.data.dynamicDealMainTermMandatoryFields;
        this.selectedDynamicCompanyKeyDates = this.data.dynamicCompanyKeyDatesMandatoryFields;
        this.selectedCustomKeyFigures = this.data.customKeyFigureFields;
        this.selectedCustomValuationAtEntry = this.data.customValuationAtEntryFields;
        this.selectedCustomOtherDealInfo = this.data.customOtherDealInfoFields;
        this.selectedCustomDealOverview = this.data.customDealOverviewFields;
        this.parameterService.getAllProcessOverViewFields().subscribe((res) => {
          this.overviewFields = res.overviewFieldsDtos;
          this.getAboutDealMandatoryFieldsSection();
          this.getAboutCompanyMandatoryFieldsSection();
          this.aboutDealSections.map((section) =>
            section.fields
              .filter((field) => this.data.mandatoryFields.indexOf(field.key) >= 0)
              .map((field) => (field.mandatory = true)),
          );
          this.aboutCompanySections.map((section) =>
            section.fields
              .filter((field) => this.data.mandatoryFields.indexOf(field.key) >= 0)
              .map((field) => (field.mandatory = true)),
          );
          this.prepareFields(res);
        });
      }
    }
  }

  prepareFields(res: any) {
    res.mainTerms.forEach((element) => {
      this.aboutDealSections
        .find((section) => section.section == OverviewFieldRelatedFieldSetEnum.MAIN_TERMS)
        .fields.push({
          id: element.id,
          label: element.value,
          mandatory: false,
          type: 'dynamicDealMainTerm',
        });
    });

    this.aboutDealSections
      .find((section) => section.section == OverviewFieldRelatedFieldSetEnum.MAIN_TERMS)
      .fields.forEach((element) => {
        if (
          this.selectedDynamicDealMainTerm != null &&
          this.selectedDynamicDealMainTerm.find((el) => el == element.id)
        ) {
          element.mandatory = true;
        }
      });
    res.companyKeyDateParameterDtos.forEach((element) => {
      this.aboutCompanySections
        .find((section) => section.section == OverviewFieldRelatedFieldSetEnum.COMPANY_DATES)
        .fields.push({
          id: element.id,
          label: element.value,
          mandatory: false,
          type: 'dynamicCompanyKeyDates',
        });
    });

    this.aboutCompanySections
      .find((section) => section.section == OverviewFieldRelatedFieldSetEnum.COMPANY_DATES)
      .fields.forEach((element) => {
        if (
          this.selectedDynamicCompanyKeyDates != null &&
          this.selectedDynamicCompanyKeyDates.find((el) => el == element.id)
        ) {
          element.mandatory = true;
        }
      });
    this.icApproval = res.icApprovalInstrumentTypes;
    let dynamicICApproval: any = [];
    this.icApproval.forEach((element) => {
      let obj: any = { id: element.id, label: element.value, mandatory: false, type: 'ICApproval' };
      dynamicICApproval.push(obj);
      element.subInstrumentType.forEach((subICApproval) => {
        let obj: any = {
          id: subICApproval.id,
          label: `${subICApproval.value} (${element.value})`,
          mandatory: false,
          type: 'SubICApproval',
        };
        dynamicICApproval.push(obj);
      });
    });
    let icApp: string;
    this.translateService.get('DEAL').subscribe((translation) => (icApp = translation.IC_APPROVAL_HEADER));

    if (this.aboutDealSections.find((section) => section.section == icApp)) {
      this.aboutDealSections.find((section) => section.section == icApp).fields = dynamicICApproval;
      this.aboutDealSections
        .find((section) => section.section == icApp)
        .fields.forEach((element) => {
          if (this.selectedDynamicICApproval.find((el) => el == element.id)) {
            element.mandatory = true;
          }
        });
    }

    this.aboutDealSections
      .find((section) => section.section == OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES)
      ?.fields.forEach((element) => {
        if (this.selectedCustomKeyFigures != null && this.selectedCustomKeyFigures.find((el) => el == element.id)) {
          element.mandatory = true;
        }
      });

    this.aboutDealSections
      .find((section) => section.section == OverviewFieldRelatedFieldSetEnum.DEAL_MULTIPLES_AT_ENTRY)
      ?.fields.forEach((element) => {
        if (
          this.selectedCustomValuationAtEntry != null &&
          this.selectedCustomValuationAtEntry.find((el) => el == element.id)
        ) {
          element.mandatory = true;
        }
      });

    this.aboutDealSections
      .find((section) => section.section == OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION)
      ?.fields.forEach((element) => {
        if (
          this.selectedCustomOtherDealInfo != null &&
          this.selectedCustomOtherDealInfo.find((el) => el == element.id)
        ) {
          element.mandatory = true;
        }
      });
    console.log(this.aboutDealSections);
  }

  cancel() {
    this.closeEvent.emit();
  }

  public filterMandatoryField(filteredFields: any[]): any[] {
    console.log(filteredFields);
    let result: any[] = [];
    filteredFields.forEach((e) => {
      if (
        e.mandatoryFieldsEnum == 'Custom_Key_Figures' ||
        e.mandatoryFieldsEnum === 'Custom_Valuation_At_Entry' ||
        e.mandatoryFieldsEnum === 'Custom_Other_Deal_Info' ||
        e.mandatoryFieldsEnum === 'Custom_DealOverviews'
      ) {
        result.push({
          id: e.id,
          label: e.label,
          mandatory: false,
          key: e.mandatoryFieldsEnum,
          visibilityKey: e.visibilityKey,
          labelKey: e.labelKey,
        });
      } else {
        let overviewConfig =
          this.overviewFieldsConfig.FieldsConfig[
            this.fieldPropertyToKeyMap.get(this.fieldLabelToPropertyMap.get(e.label))
          ];
        if (!isNil(overviewConfig))
          result.push({
            label: e.label,
            mandatory: false,
            key: e.mandatoryFieldsEnum,
            visibilityKey: overviewConfig.visibilityKey,
            labelKey: overviewConfig.labelKey,
          });
      }
    });
    return result;
  }

  visibleElements(overviewFields: any, fieldset: string, subFieldset: string, customMandatoryFieldsEnum?: string) {
    return this.overviewFields.filter((e) => {
      let fieldsetConfig = this.overviewFieldsConfig.FieldSetsConfig[fieldset][subFieldset];
      let key = this.fieldPropertyToKeyMap.get(this.fieldLabelToPropertyMap.get(e.label));
      if (
        (!isNil(e.mandatoryFieldsEnum) &&
          fieldsetConfig[key] &&
          ((this.overviewFieldsDefinition[key] != undefined &&
            this.overviewFieldsDefinition[key].visibilityKey != null &&
            this.featureToggleService.isVisible(this.overviewFieldsDefinition[key].visibilityKey) == true) ||
            this.overviewFieldsDefinition[key].visibilityKey == null)) ||
        (!isNil(customMandatoryFieldsEnum) && e.mandatoryFieldsEnum == customMandatoryFieldsEnum)
      )
        return e;
    });
  }
  getAboutDealMandatoryFieldsSection() {
    let profile: string;
    let cashInOut: string;
    let multipeAtEntry: string;
    let keyFigures: string;
    let icApp: string;
    this.translateService.get('FIELDS').subscribe((translation) => {
      cashInOut = translation.DEAL_CASH_IN_OUT;
      profile = translation.DEAL_PROFILE;
    });
    this.translateService.get('DEAL').subscribe((translation) => {
      multipeAtEntry = translation.MULTIPLES_ENTRY;
      icApp = translation.IC_APPROVAL_HEADER;
      keyFigures = translation.COMPANYSIZE;
    });

    let result = [
      {
        section: profile,
        fields: this.filterMandatoryField(this.visibleElements(this.overviewFields, 'DEAL_PROFILE', 'ALL_FIELDS')),
      },
      {
        section: cashInOut,
        fields: this.filterMandatoryField(this.visibleElements(this.overviewFields, 'DEAL_CASH_IN_OUT', 'ALL_FIELDS')),
      },
      {
        section: keyFigures,
        fields: this.filterMandatoryField(
          this.visibleElements(this.overviewFields, 'DEAL_KEY_FIGURES', 'ALL_FIELDS', 'Custom_Key_Figures'),
        ),
      },
      {
        section: OverviewFieldRelatedFieldSetEnum.MAIN_TERMS.toString(),
        fields: this.filterMandatoryField(this.visibleElements(this.overviewFields, 'MAIN_TERMS', 'ALL_FIELDS')),
      },
      {
        section: multipeAtEntry,
        fields: this.filterMandatoryField(
          this.visibleElements(
            this.overviewFields,
            'DEAL_MULTIPLES_AT_ENTRY',
            'ALL_FIELDS',
            'Custom_Valuation_At_Entry',
          ),
        ),
      },
      {
        section: icApp,
        fields: this.filterMandatoryField(this.visibleElements(this.overviewFields, 'DEAL_IC_APPROVAL', 'ALL_FIELDS')),
      },
      {
        section: OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION.toString(),
        fields: this.filterMandatoryField(
          this.visibleElements(this.overviewFields, 'DEAL_OTHER_INFORMATION', 'ALL_FIELDS'),
        ),
      },
    ];
    this.aboutDealSections = result;

    this.formBuilderService.getDealOverviewCustomForms().subscribe((res: CustomForm[]) => {
      res.forEach((form: CustomForm) => {
        //Add custom fieldsets and its custom overviews to aboutDealSections
        for (let fieldSet of form.fieldSets) {
          this.aboutDealSections.push({
            section: fieldSet.fieldsetName,
            fields: this.filterMandatoryField(
              fieldSet.fields
                .filter((field) => field.fieldType !== CustomFieldTypeEnum.retrieved_field)
                .map((field) => {
                  field.relatedOverviewField.label = this.lang === 'en' ? field.fieldName : field.frenchFieldName;
                  return field.relatedOverviewField;
                }),
            ),
          });
        }

        if (this.selectedCustomDealOverview != null && this.selectedCustomDealOverview.length > 0) {
          //check if there ae checked custom overviews
          const customFieldSetsName: string[] = form.fieldSets.map((fs) => fs.fieldsetName);
          customFieldSetsName.forEach((fieldsetName: string) => {
            this.aboutDealSections
              .find((section) => section.section === fieldsetName)
              .fields.forEach((element) => {
                if (this.selectedCustomDealOverview.includes(element.id)) {
                  element.mandatory = true;
                }
              });
          });
        }
      });
    });
  }

  getAboutCompanyMandatoryFieldsSection() {
    let result = [
      {
        section: OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION,
        fields: this.filterMandatoryField(
          this.visibleElements(this.overviewFields, 'COMPANY_MAIN_INFORMATION', 'ALL_FIELDS'),
        ),
      },
      {
        section: OverviewFieldRelatedFieldSetEnum.COMPANY_INTERNAL_CONTACTS,
        fields: this.filterMandatoryField(
          this.visibleElements(this.overviewFields, 'COMPANY_INTERNAL_CONTACTS', 'ALL_FIELDS'),
        ),
      },
      {
        section: OverviewFieldRelatedFieldSetEnum.COMPANY_REGION,
        fields: this.filterMandatoryField(this.visibleElements(this.overviewFields, 'COMPANY_REGION', 'ALL_FIELDS')),
      },
      {
        section: OverviewFieldRelatedFieldSetEnum.COMPANY_OTHER_INFORMATION,
        fields: this.filterMandatoryField(
          this.visibleElements(this.overviewFields, 'COMPANY_OTHER_INFORMATION', 'ALL_FIELDS'),
        ),
      },
      {
        section: OverviewFieldRelatedFieldSetEnum.COMPANY_ACTIVITY,
        fields: this.filterMandatoryField(this.visibleElements(this.overviewFields, 'COMPANY_ACTIVITY', 'ALL_FIELDS')),
      },
      {
        section: OverviewFieldRelatedFieldSetEnum.COMPANY_DATES,
        fields: this.filterMandatoryField(this.visibleElements(this.overviewFields, 'COMPANY_DATES', 'ALL_FIELDS')),
      },
    ];
    this.aboutCompanySections = result;
  }

  save() {
    const mandatoryFields = [];
    const dynamicICApprovalMandatoryFields = [];
    const dynamicSubICApprovalMandatoryFields = [];
    const dynamicDealMainTermMandatoryFields = [];
    const dynamicCompanyKeyDatesMandatoryFields = [];
    const customKeyFigureFields = [];
    const customValuationAtEntryFields = [];
    const customOtherDealInfoFields = [];
    const customDealOverviewFields = [];
    console.log('mandatory fields this.aboutDealSections');
    console.log(this.aboutDealSections);
    this.aboutDealSections.map((section) =>
      section.fields
        .filter((f) => f.mandatory === true)
        .map((field) => {
          if (field.id == undefined) {
            mandatoryFields.push(field.key);
          }
          if (field.type == 'ICApproval') {
            dynamicICApprovalMandatoryFields.push(field.id);
          }
          if (field.type == 'SubICApproval') {
            dynamicSubICApprovalMandatoryFields.push(field.id);
          }
          if (field.type == 'dynamicDealMainTerm') {
            dynamicDealMainTermMandatoryFields.push(field.id);
          }
          if (field.key == 'Custom_Key_Figures') {
            customKeyFigureFields.push(field.id);
          }
          if (field.key == 'Custom_Valuation_At_Entry') {
            customValuationAtEntryFields.push(field.id);
          }
          if (field.key == 'Custom_Other_Deal_Info') {
            customOtherDealInfoFields.push(field.id);
          }
          if (field.key == 'Custom_DealOverviews') {
            customDealOverviewFields.push(field.id);
          }
        }),
    );
    this.aboutCompanySections.map((section) =>
      section.fields
        .filter((f) => f.mandatory === true)
        .map((field) => {
          if (field.type == 'dynamicCompanyKeyDates') {
            dynamicCompanyKeyDatesMandatoryFields.push(field.id);
          }
        }),
    );

    this.aboutCompanySections.map((section) =>
      section.fields
        .filter((field) => field.mandatory === true)
        .map((field) => {
          if (field.id == undefined) {
            mandatoryFields.push(field.key);
          }
        }),
    );
    console.log({
      mandatoryFields,
      dynamicICApprovalMandatoryFields,
      dynamicSubICApprovalMandatoryFields,
      dynamicDealMainTermMandatoryFields,
      dynamicCompanyKeyDatesMandatoryFields,
      customKeyFigureFields,
      customOtherDealInfoFields,
      customValuationAtEntryFields,
      customDealOverviewFields,
    });
    this.dataChangeEvent.emit({
      mandatoryFields,
      dynamicICApprovalMandatoryFields,
      dynamicSubICApprovalMandatoryFields,
      dynamicDealMainTermMandatoryFields,
      dynamicCompanyKeyDatesMandatoryFields,
      customKeyFigureFields,
      customOtherDealInfoFields,
      customValuationAtEntryFields,
      customDealOverviewFields,
    });
    this.closeEvent.emit();
  }
}
