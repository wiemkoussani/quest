import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { TemplateGroup } from '../models/template-group';
import { TemplateService } from '../services/template.service';
import { Window } from 'window-lib';
import { NgForm } from '@angular/forms';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-template-group-details',
  templateUrl: './template-group-details.component.html',
  styleUrls: ['./template-group-details.component.css'],
})
export class TemplateGroupDetailsComponent extends Window implements OnInit {
  @Input() templateCategory;
  @ViewChild('form', { static: true }) ngForm: NgForm;
  group: TemplateGroup = { id: null, name: '', category: '', templates: [] };
  submitted: boolean = false;
  parameters: { templates: any[] } = { templates: [] };

  constructor(private templateService: TemplateService, private globalMessageService: GlobalMessageService) {
    super();
  }

  ngOnInit(): void {
    this.templateCategory = this.data.category;
    if (this.data.group != null) {
      this.group = this.data.group;
    } else {
      this.group.category = this.templateCategory.value;
      this.group.templates = [];
    }
    this.templateService.getTemplateAffectationParameters().subscribe((res) => {
      this.parameters.templates = res.templates.filter((t) => t.categoryParam.value == this.templateCategory.value);
    });
  }

  save(invalid: boolean) {
    this.submitted = true;
    if (invalid || !this.ngForm.form.valid) {
      return;
    }
    this.templateService.saveTemplateGroup(this.group).subscribe(
      () => {
        this.dataChangeEvent.emit();
        this.closeWindow();
      },
      (err) => {
        if (err.status == 400) {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Duplicate Name',
            'Error',
          );
        }
      },
    );
  }
}
