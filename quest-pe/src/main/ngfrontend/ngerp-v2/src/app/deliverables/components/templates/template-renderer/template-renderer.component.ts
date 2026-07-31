import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { FormElement, FormSchema } from '../../../models/form-schema';
import { FormBuilderService } from '../../../services/form-builder.service';
import { RootElementService } from '../../../services/template/containersElement/root-element.service';
import { isNil, isUndefined } from 'lodash';
import { noop } from 'rxjs';
import { TemplateService } from '../../../services/template.service';
import { saveAs } from 'file-saver';
import { Period } from '../../../models/Period';
import { MetricTemplateInstance } from '../../../models/MetricTemplateInstance';

@Component({
  selector: 'app-template-renderer',
  templateUrl: './template-renderer.component.html',
  styleUrls: ['./template-renderer.component.css'],
  providers: [FormBuilderService, RootElementService],
})
export class TemplateRendererComponent implements OnInit {
  @Input() metricTemplateInstance: MetricTemplateInstance;
  @Input() isEmptyValue: boolean;
  @ViewChild('templateSchemaViewContainerRef', { read: ViewContainerRef, static: true })
  templateSchemaViewContainerRef: ViewContainerRef;
  @Output() onFinishRendering: EventEmitter<Map<string, FormElement>> = new EventEmitter();
  schemaKeyToFormElementMap: Map<string, FormElement>;

  constructor(
    private formBuilderService: FormBuilderService,
    private containerService: RootElementService,
    private templateService: TemplateService,
  ) {}

  _data: {
    templateSchema: FormSchema;
    submission?: string;
    templateId?: number;
    withExport?: boolean;
    displayMode?: string;
    companyId?: number;
    sourceDate?: Date;
  } = { templateSchema: new FormSchema() };

  @Input() set data(value: {
    templateSchema: FormSchema;
    submission?: string;
    templateId?: number;
    withExport?: boolean;
    displayMode?: string;
    companyId?: number;
    sourceDate?: Date;
    metricTemplateInstanceId?: number;
  }) {
    this._data = value;
    isUndefined(this._data.withExport) ? (this._data.withExport = true) : noop();
    !isNil(this._data.templateSchema)
      ? this.renderTemplate(this._data.templateSchema, this._data.submission, this._data.companyId)
      : noop();
  }

  ngOnInit() {
    console.log({ metricTemplateInstance: this.metricTemplateInstance });
    console.log(this.isEmptyValue);
  }

  exportTemplateSchema() {
    this.templateService.exportSchema(this._data.templateId).subscribe((res) => {
      this.templateService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'template.xlsx');
      });
    });
  }

  private async renderTemplate(schema, submission, companyId) {
    if (!isNil(this.metricTemplateInstance)) {
      this.metricTemplateInstance.period.convertTitleCaseToEnum(this.metricTemplateInstance.period);
    }
    this.templateSchemaViewContainerRef.clear();
    const submissionAtPeriod = {
      consultationDate: this._data.sourceDate,
      submission,
      period: this.metricTemplateInstance != undefined ? this.metricTemplateInstance.period : null,
    };
    this.schemaKeyToFormElementMap = await this.formBuilderService.renderAll(
      this.isEmptyValue,
      schema,
      this.templateSchemaViewContainerRef,
      this.containerService.getMap(),
      this._data.displayMode,
      this._data.sourceDate,
      {
        metricTemplateInstanceId: this.metricTemplateInstance != undefined ? this.metricTemplateInstance.id : null,
        submissionAtPeriod,
      },
    );
    this.onFinishRendering.emit(this.schemaKeyToFormElementMap);
    if (!isNil(submission)) {
      this.formBuilderService.bindSubmissionStringToTemplateElement(submission, this.schemaKeyToFormElementMap);
      console.log(this.schemaKeyToFormElementMap);
    }
    this.formBuilderService.setCompanyId(companyId);
    // this.formBuilderService.calculateDecimals('templateRenderer', companyId, this._data.sourceDate);
    this.formBuilderService.calculateDecimals(
      'templateRenderer',
      companyId,
      this.metricTemplateInstance.category,
      this.metricTemplateInstance.templateDto.name,
      this.metricTemplateInstance.id,
      submissionAtPeriod,
    );
  }
}
