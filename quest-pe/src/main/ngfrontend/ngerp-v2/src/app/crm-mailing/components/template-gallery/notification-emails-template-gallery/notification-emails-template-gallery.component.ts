import { Component, OnInit } from '@angular/core';
import { TemplateService } from '../../../services/template/template.service';
import { Template } from '../../../models/template';
import { TemplateEditorComponent } from '../../template-editor/template-editor.component';
import { LARGE } from 'utils-lib';
import { WindowConfigService, WindowService } from 'window-lib';

@Component({
  selector: 'app-notification-emails-template-gallery',
  templateUrl: './notification-emails-template-gallery.component.html',
  styleUrls: ['./notification-emails-template-gallery.component.css'],
})
export class NotificationEmailsTemplateGalleryComponent implements OnInit {
  templates: Template[] = [];
  loading: boolean = true;
  constructor(
    private templateService: TemplateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}

  ngOnInit(): void {
    this.loadTemplates();
  }

  loadTemplates() {
    this.templateService.getTemplatesFromGalleryByType('NOTIFICATION').subscribe((templates) => {
      this.templates = templates;
      this.loading = false;
    });
  }

  openEditorWindow(selectedTemplate: any) {
    const data = { templateId: selectedTemplate.id, type: 'NOTIFICATION' };
    this.windowService
      .openWindow(TemplateEditorComponent, data, this.windowConfigService.createConfig(LARGE, 'email editor'))
      .then((editorWindow) => {
        editorWindow.onDataChange.subscribe(() => {});
      });
  }
}
