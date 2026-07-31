import { Component, OnInit } from '@angular/core';
import { Template } from 'src/app/crm-mailing/models/template';
import { MailingTemplateRelatedToEnum } from '../../../models/MailingTemplateRelatedToEnum';
import { TemplateService } from '../../../services/template/template.service';

@Component({
  selector: 'app-unlayer-template-import-steps',
  templateUrl: './unlayer-template-import-steps.component.html',
  styleUrls: ['./unlayer-template-import-steps.component.css'],
})
export class UnlayerTemplateImportStepsComponent implements OnInit {
  template = new Template();

  constructor(private templateService: TemplateService) {}

  ngOnInit(): void {}

  save() {
    this.createTemplate();
    this.templateService.importTemplateFromJson(this.template).subscribe((result) => {});
  }

  createTemplate() {
    this.template.creationDate = Date.now();
    this.template.isGallery = true;
    this.template.relatedTo = MailingTemplateRelatedToEnum.CUSTOMIZED;
  }
}
