import { Component, Input, OnInit } from '@angular/core';
import { FormElement, FormSchema } from '../../../models/form-schema';
import { FormBuilderService } from '../../../services/form-builder.service';
import { TemplateService } from '../../../services/template.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-submit-template-data',
  templateUrl: './submit-template-data.component.html',
  styleUrls: ['./submit-template-data.component.css'],
})
export class SubmitTemplateDataComponent extends Window implements OnInit {
  @Input() data: { templateSchema: FormSchema; submission?: string; templateId?: number } = {
    templateSchema: new FormSchema(),
  };
  schemaKeyToFormElementMap: Map<string, FormElement> = new Map();

  constructor(private formBuilderService: FormBuilderService, private templateService: TemplateService) {
    super();
  }
  ngOnInit() {}
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.dataChangeEvent.emit({
      submission: this.formBuilderService.generateSubmissionStringFromTemplateElements(this.schemaKeyToFormElementMap),
    });
  }
  handleOnFinishRendering(schemaKeyToFormElementMap: Map<string, FormElement>) {
    this.schemaKeyToFormElementMap = schemaKeyToFormElementMap;
  }
}
