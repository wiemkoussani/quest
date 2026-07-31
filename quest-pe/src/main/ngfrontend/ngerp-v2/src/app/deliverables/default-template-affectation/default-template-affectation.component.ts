import { Component, Input, OnInit } from '@angular/core';
import { TemplateService } from '../services/template.service';
import { Template } from '../models/template';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TemplateDefaultAllocation } from '../models/template-default-allocation';

@Component({
  selector: 'app-default-template-affectation',
  templateUrl: './default-template-affectation.component.html',
  styleUrls: ['./default-template-affectation.component.css'],
})
export class DefaultTemplateAffectationComponent implements OnInit {
  defaultStrategy: 'ALL' | 'NONE' | 'CUSTOM' = 'ALL';
  parameters: { templates: any } = { templates: [] };
  customAffectationTemplates: Template[] = [];
  @Input() _category;

  get category() {
    return this._category;
  }
  set category(value) {
    this._category = value;
    this.templateService.getTemplateDefaultRules(this.category).subscribe((res: TemplateDefaultAllocation) => {
      if (res == null) {
        this.defaultStrategy = 'ALL';
        this.customAffectationTemplates = [];
      } else {
        this.defaultStrategy = res.defaultStrategy;
        this.customAffectationTemplates = res.customAffectationTemplates;
      }
    });
    this.templateService.getTemplateAffectationParameters().subscribe((res) => {
      this.parameters.templates = res.templates.filter((t) => t.categoryParam.value == this.category);
    });
  }
  constructor(private templateService: TemplateService, private globalMessageService: GlobalMessageService) {
    this.templateService.getTemplateAffectationParameters().subscribe((res) => {
      this.parameters.templates = res.templates.filter((t) => t.categoryParam.value == this.category);
    });
  }

  ngOnInit(): void {
    this.templateService.getTemplateDefaultRules(this.category).subscribe((res: TemplateDefaultAllocation) => {
      if (res == null) {
        this.defaultStrategy = 'ALL';
        this.customAffectationTemplates = [];
      } else {
        this.defaultStrategy = res.defaultStrategy;
        this.customAffectationTemplates = res.customAffectationTemplates;
      }
    });
  }

  save() {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      'Template Affectation Rule has been saved',
      'Success',
    );
  }
}
