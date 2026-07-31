import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { TemplateService } from '../../../services/template/template.service';
import { MailingTemplateRelatedToEnum } from '../../../models/MailingTemplateRelatedToEnum';

@Component({
  selector: 'app-unlayer-template-gallery',
  templateUrl: './unlayer-template-gallery.component.html',
  styleUrls: ['./unlayer-template-gallery.component.css'],
})
export class UnlayerTemplateGalleryComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  templates: any[] = [];
  loading: boolean = true;

  constructor(private templateService: TemplateService, private sanitizer: DomSanitizer) {}

  ngOnInit(): void {
    this.loadTemplateFromApi();
  }

  loadTemplateFromApi(): void {
    this.templateService.loadTemplatesFromApi().subscribe((res) => {
      this.templates = res;
      this.loading = false;
    });
  }

  addToQuestGallery(template) {
    template.id = null;
    template.isGallery = true;
    template.relatedTo = MailingTemplateRelatedToEnum.CUSTOMIZED;
    template.creationDate = new Date();
    this.templateService.createOrUpdateTemplate(template).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
    console.log(template);
  }
}
