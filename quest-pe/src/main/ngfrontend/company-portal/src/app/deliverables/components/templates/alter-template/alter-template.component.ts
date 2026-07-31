import { Component, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import { TemplateService } from '../../../services/template.service';
import { Template } from '../../../models/template';
import { SelectItem } from 'primeng/api';

@Component({
  selector: 'app-add-template',
  templateUrl: './alter-template.component.html',
  styleUrls: ['./alter-template.component.css'],
})
export class AlterTemplateComponent implements OnInit {
  @ViewChild('addTemplateForm', { static: true }) addTemplateForm: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  data: { template: Template } = null;
  formTemplate: Template = new Template();
  isSaveBtnClicked: boolean = false;
  templateCategoryOptions: SelectItem[] = [
    { label: 'Financial', value: 'FINANCIAL' },
    { label: 'Impact Data', value: 'IMPACT_DATA' },
    { label: 'Operating Metrics', value: 'OPERATING_METRICS' },
  ];
  constructor(private templateService: TemplateService) {}

  ngOnInit() {
    if (this.data != null) {
      this.formTemplate = this.data.template;
    }
    this.addTemplateForm.control.markAsUntouched();
    this.addTemplateForm.control.markAsPristine();
  }
  cancel() {
    this.closeEvent.emit();
  }
  saveTemplate() {
    this.isSaveBtnClicked = true;
    if (this.addTemplateForm.form.valid) {
      if (this.data == null) {
        this.templateService.saveTemplate(this.formTemplate).subscribe((res) => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
      } else {
        this.templateService.updateTemplate(this.formTemplate.id, this.formTemplate).subscribe((res) => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
      }
    }
  }
}
