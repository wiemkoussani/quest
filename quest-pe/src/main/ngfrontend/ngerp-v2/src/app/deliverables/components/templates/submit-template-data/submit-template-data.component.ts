import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { FormElement, FormElementSchema, FormSchema } from '../../../models/form-schema';
import { FormBuilderService } from '../../../services/form-builder.service';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { MetricService } from 'src/app/deliverables/services/metric-service.service';
import { Review } from '../../../models/review';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { MetricTemplateInstance } from '../../../models/MetricTemplateInstance';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-submit-template-data',
  templateUrl: './submit-template-data.component.html',
  styleUrls: ['./submit-template-data.component.css'],
})
export class SubmitTemplateDataComponent extends AuditComponent implements OnInit {
  @Input() data: {
    templateSchema: FormSchema;
    submission?: string;
    templateId?: number;
    displayMode?: string;
    companyId?: number;
    addReview?: boolean;
    editReview?: boolean;
    metricTemplateInstanceId?: number;
    review?: Review;
    metricTemplateInstance?: MetricTemplateInstance;
  } = { templateSchema: new FormSchema() };
  @Input() addReview: boolean = false;
  @Input() editReview: boolean = false;
  schemaKeyToFormElementMap: Map<string, FormElement> = new Map();
  initialSubmission;
  isSaveClicked: boolean = false;
  isEmptyValue = true;
  review: Review = { description: '', date: null };
  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private formBuilderService: FormBuilderService,
    private metricService: MetricService,
  ) {
    super(sharedService);
  }
  ngOnInit() {
    console.log('app-submit-template-data', this.data);
    this.data.templateSchema.components.map((component) => {
      component.components.map((comp) => {
        if (!isNil(comp.data))
          this.metricService.getLastMetricDefinitionById(comp.data.id).subscribe((res) => {
            comp.data.definitions = res;
          });
      });
    });
    this.addReview = this.data.addReview;
    this.editReview = this.data.editReview;
    if (this.data.review != undefined) {
      this.review = this.data.review;
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  save(invalid: boolean) {
    this.isSaveClicked = true;
    if (invalid) {
      return;
    }
    if (this.addReview || this.editReview) {
      if (this.review.description == null || this.review.date == null) {
        return;
      }
    }
    const submission = this.formBuilderService.generateSubmissionStringFromTemplateElements(
      this.schemaKeyToFormElementMap,
    );
    if (this.isAllRequiredFieldsFilled(this.data.templateSchema, submission)) {
      const result = this.addReview || this.editReview ? { review: this.review, submission } : { submission };
      this.dataChangeEvent.emit(result);
      this.closeEvent.emit();
    }
  }
  handleOnFinishRendering(schemaKeyToFormElementMap: Map<string, FormElement>) {
    this.schemaKeyToFormElementMap = schemaKeyToFormElementMap;
    if (isNil(this.data.submission)) {
      this.initialSubmission = this.formBuilderService.generateSubmissionStringFromTemplateElements(
        this.schemaKeyToFormElementMap,
      );
    }
  }
  private isAllRequiredFieldsFilled(templateSchema: FormSchema, submission: string) {
    function extractRequiredFields(templateSchema: FormSchema) {
      const result: FormElementSchema[] = [];
      templateSchema.components.map((container) => {
        container.components.map((field) => {
          if (field.required == 'true') {
            result.push(field);
          }
        });
      });
      return result;
    }
    const unfilledElements: FormElement[] = [];
    const allRequiredFields: FormElementSchema[] = extractRequiredFields(templateSchema);
    const jsonSubmission = JSON.parse(submission);
    allRequiredFields.forEach((requiredField) => {
      console.log('-------------------------------------------------------------------------');
      console.log(requiredField);
      console.log(jsonSubmission);
      console.log(jsonSubmission[requiredField.key]);
      console.log(isNil(jsonSubmission[requiredField.key]));
      console.log(jsonSubmission[requiredField.key]._value != undefined);
      console.log(jsonSubmission[requiredField.key]._value == null);
      console.log(jsonSubmission[requiredField.key]._value == 'null');
      console.log(jsonSubmission[requiredField.key]._value == undefined);
      console.log(jsonSubmission[requiredField.key] == null);
      console.log(jsonSubmission[requiredField.key] == '');
      if (
        isNil(jsonSubmission[requiredField.key]) ||
        (requiredField.key.includes('DECIMAL') &&
          (jsonSubmission[requiredField.key]._value == null || jsonSubmission[requiredField.key]._value == 'null')) ||
        (!requiredField.key.includes('DECIMAL') &&
          (jsonSubmission[requiredField.key] == null || jsonSubmission[requiredField.key] == ''))
      ) {
        unfilledElements.push(this.schemaKeyToFormElementMap.get(requiredField.key));
      }
    });
    unfilledElements.forEach((element) => {
      element.isValid = false;
    });
    return unfilledElements.length == 0;
  }
}
