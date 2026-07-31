import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { FormElement, FormSchema } from '../../../models/form-schema';
import { FormBuilderService } from '../../../services/form-builder.service';
import { RootElementService } from '../../../services/template/containersElement/root-element.service';
import { isNil, isUndefined } from 'lodash';
import { noop } from 'rxjs';
import { TemplateService } from '../../../services/template.service';

@Component({
  selector: 'app-template-renderer',
  templateUrl: './template-renderer.component.html',
  styleUrls: ['./template-renderer.component.css'],
  providers: [FormBuilderService, RootElementService],
})
export class TemplateRendererComponent implements OnInit {
  _data: {
    templateSchema: FormSchema;
    submission?: string;
    templateId?: number;
    withExport?: boolean;
    displayMode?: string;
  } = { templateSchema: new FormSchema() };
  @Input() set data(value: {
    templateSchema: FormSchema;
    submission?: string;
    templateId?: number;
    withExport?: boolean;
    displayMode?: string;
  }) {
    this._data = value;
    isUndefined(this._data.withExport) ? (this._data.withExport = true) : noop();
    !isNil(this._data.templateSchema)
      ? this.renderTemplate(this._data.templateSchema, this._data.submission)
      : noop();
  }
  @ViewChild('templateSchemaViewContainerRef', { read: ViewContainerRef, static: true })
  templateSchemaViewContainerRef: ViewContainerRef;
  @Output() onFinishRendering: EventEmitter<Map<string, FormElement>> = new EventEmitter();
  schemaKeyToFormElementMap: Map<string, FormElement>;
  constructor(
    private formBuilderService: FormBuilderService,
    private containerService: RootElementService,
    private templateService: TemplateService,
  ) {}
  ngOnInit() {}
  private renderTemplate(schema, submission) {
    this.templateSchemaViewContainerRef.clear();
    this.schemaKeyToFormElementMap = this.formBuilderService.renderAll(
      schema,
      this.templateSchemaViewContainerRef,
      this.containerService.getMap(),
      this._data.displayMode,
    );
    this.onFinishRendering.emit(this.schemaKeyToFormElementMap);
    if (!isNil(submission)) {
      this.formBuilderService.bindSubmissionStringToTemplateElement(submission, this.schemaKeyToFormElementMap);
      console.log(this.schemaKeyToFormElementMap);
    }
  }
}
