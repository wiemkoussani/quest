import { Component, ElementRef, EventEmitter, Inject, OnInit, Output, Renderer2 } from '@angular/core';
import {
  CustomFieldSet,
  CustomFieldTypeEnum,
  CustomForm,
  CustomTabView,
  CustomTabViewValues,
  FieldConfigurationShortcut,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { FormBuilderServiceInterface } from '../../interfaces/form-builder-service.interface';
import { globalMessageServiceInterface } from '../../interfaces/global-message-service.interface';
import { AuditComponent, SharedAuditServiceInterface } from 'utils-lib';
import { isNil } from 'lodash';

@Component({
  selector: 'lib-custom-dynamic-tab-view',
  templateUrl: './custom-dynamic-tab-view.component.html',
  styleUrls: ['./custom-dynamic-tab-view.component.css'],
})
export class CustomDynamicTabViewComponent extends AuditComponent implements OnInit {
  @Output() submittedFormUpdated = new EventEmitter();
  customTabView: CustomTabView;
  customForm: CustomForm;
  submitted: boolean = false;
  validCustomFields: boolean = true;
  customDealOverviewsConfigMap = new Map<number, FieldConfigurationShortcut>();

  constructor(
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    @Inject('SharedAuditService') private sharedAuditService: SharedAuditServiceInterface,
  ) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    this.initCustomForm();
  }

  initCustomForm() {
    this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id, this.data.id).subscribe(
      (customForm) => {
        this.customForm = customForm;
        this.initCustomFieldVisibility(customForm);
      },
      (err) => {
        console.error(err);
      },
    );
  }

  private initCustomFieldVisibility(customForm) {
    if (
      isNil(this.data) ||
      isNil(this.data.currentStatusFieldsConfig) ||
      this.data.currentStatusFieldsConfig.length == 0
    )
      return;
    const customOverviewsFieldSetsList: CustomFieldSet[] = customForm.fieldSets;
    customOverviewsFieldSetsList.forEach((fieldset) => {
      fieldset.fields.forEach((dealOverview) => {
        if (dealOverview.fieldType !== CustomFieldTypeEnum.retrieved_field) {
          const dealOverviewConfig = this.data.currentStatusFieldsConfig.find(
            (config) => config.overviewId === dealOverview.relatedOverviewField.id,
          );
          this.customDealOverviewsConfigMap.set(dealOverview.id, dealOverviewConfig);
        }
      });
    });
  }

  saveTabView() {
    this.submitted = true;
    if (!this.validCustomFields) return;
    let customTabViewValues = new CustomTabViewValues(this.customTabView.id, this.data.id, this.data.submittedForm);
    this.formBuilderService
      .saveSubmittedFormFormByTabView(customTabViewValues)
      .subscribe((res: CustomTabViewValues) => {
        this.data.submittedForm = res.submittedForm;
        this.submittedFormUpdated.emit(res.submittedForm);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          `Changes saved successfully For ${this.customTabView.tabViewName} Tab`,
          NotificationTypeEnum.Save,
        );
      });
  }
  cancel() {}
}
