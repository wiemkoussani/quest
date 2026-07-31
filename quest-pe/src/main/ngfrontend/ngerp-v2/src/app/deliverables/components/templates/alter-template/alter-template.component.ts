import { ChangeDetectorRef, Component, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import { TemplateService } from '../../../services/template.service';
import { Template } from '../../../models/template';
import { SelectItem, MessageService } from 'primeng/api';
import { MetricInstanceService } from 'src/app/deliverables/services/metric-instance.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';
import { isNil } from 'lodash';

@Component({
  selector: 'app-add-template',
  templateUrl: './alter-template.component.html',
  styleUrls: ['./alter-template.component.css'],
})
export class AlterTemplateComponent implements OnInit {
  @ViewChild('addTemplateForm', { static: true }) addTemplateForm: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  data: { template: Template; isClone: boolean } = null;
  formTemplate: Template = new Template();
  isSaveBtnClicked: boolean = false;
  categories: any[] = [];
  templateCategoryOptions: SelectItem[] = [];

  layoutSelectionByIndex: Map<string, boolean> = new Map();

  constructor(
    private templateService: TemplateService,
    private metricInstanceService: MetricInstanceService,
    private cdr: ChangeDetectorRef,
    private globalMessageService: GlobalMessageService,
  ) {
    this.layoutSelectionByIndex.set('FULLGROUP_FULLMETRIC', false);
    this.layoutSelectionByIndex.set('FULLGROUP_HALFMETRIC', false);
    this.layoutSelectionByIndex.set('HALFGROUP_FULLMETRIC', false);
    this.layoutSelectionByIndex.set('HALFGROUP_HALFMETRIC', false);
  }

  ngOnInit() {
    console;
    if (this.data != null) {
      this.formTemplate = this.data.template;
      this.layoutSelectionByIndex.set(this.data.template.displayMode, true);
    }
    this.addTemplateForm.control.markAsUntouched();
    this.addTemplateForm.control.markAsPristine();
    this.getMetricsCategories();
  }
  cancel() {
    this.closeEvent.emit();
  }
  async saveTemplate() {
    this.isSaveBtnClicked = true;
    console.log(this.formTemplate);
    if (this.addTemplateForm.form.valid) {
      if (this.data == null) {
        await this.templateService
          .chackDuplicateName(this.formTemplate.name)
          .toPromise()
          .then((res) => {
            if (res['alreadyExists']) {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Error,
                'Template name already exists',
                'Duplicate Name',
              );
            } else {
              this.templateService.saveTemplate(this.formTemplate).subscribe((res) => {
                this.dataChangeEvent.emit();
                this.closeEvent.emit();
              });
            }
          });
      } else if (this.data.isClone == false) {
        this.templateService.updateTemplate(this.formTemplate.id, this.formTemplate).subscribe((res) => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
      } else {
        await this.templateService
          .chackDuplicateName(this.formTemplate.name)
          .toPromise()
          .then((res) => {
            if (res['alreadyExists']) {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Error,
                'Template name already exists',
                'Duplicate Name',
              );
            } else {
              this.templateService.cloneTemplate(this.formTemplate).subscribe((res) => {
                this.dataChangeEvent.emit();
                this.closeEvent.emit();
              });
            }
          });
      }
    }
  }

  selectDefaultValues() {
    if (isNil(this.data)) {
      this.categories.forEach((category: any) => {
        if (category.defaultValue) {
          this.cdr.detectChanges();
          this.formTemplate.categoryParam = { ...category };
        }
      });
    }
  }

  onLayoutSelect(displayMode: string) {
    this.layoutSelectionByIndex.forEach((value, key) => {
      this.layoutSelectionByIndex.set(key, key == displayMode);
    });
    this.formTemplate.displayMode = displayMode;
  }

  getMetricsCategories() {
    return this.metricInstanceService.getMetricsCategories().subscribe((res) => {
      this.categories = [...res];
      this.selectDefaultValues();
    });
  }
}
