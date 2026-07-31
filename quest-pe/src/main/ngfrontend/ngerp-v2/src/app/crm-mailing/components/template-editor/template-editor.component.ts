import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';

import { EmailEditorComponent, EmailEditorModule } from 'utils-lib';
import { TemplateService } from '../../services/template/template.service';
import { Template } from '../../models/template';
import { MergeTagsService } from '../../services/merge-tags/merge-tags.service';
import { MergeTags } from '../../models/mergeTags';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { MailingTemplateRelatedToEnum } from '../../models/MailingTemplateRelatedToEnum';
import { isNil } from 'lodash';

declare var unlayer: any;

@Component({
  selector: 'app-template-editor',
  templateUrl: './template-editor.component.html',
  styleUrls: ['./template-editor.component.css'],
})
export class TemplateEditorComponent implements OnInit {
  @Input() data: any;

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  title = 'angular-email-editor';
  template: Template = new Template();
  moduleLoaded = false;
  tagsLoaded = false;
  mergeTags: MergeTags[] = [];
  mergeTagsObject: any;
  imgURL: string | ArrayBuffer;
  imagePath: File;
  @ViewChild(EmailEditorComponent) private emailEditor!: EmailEditorComponent;

  constructor(
    private templateService: TemplateService,
    private mergeTagsService: MergeTagsService,
    private globalMessageService: GlobalMessageService,
  ) {}

  onSubmit() {
    if (!this.template.name) {
      alert('The template name is required');
      return;
    }
  }

  ngOnInit(): void {
    this.getTemplate();
  }

  getTemplate() {
    if (!isNil(this.data.templateId)) {
      this.templateService.getTemplate(this.data.templateId).subscribe((res) => {
        this.template = res;
        this.loadModule();
        this.loadMergeTags();
      });
    } else {
      this.loadModule();
      this.tagsLoaded = true;
    }
  }

  async loadModule() {
    const { EmailEditorComponent, EmailEditorModule } = await import('utils-lib');
    this.moduleLoaded = true;
  }

  async editorLoaded() {
    if (!this.emailEditor) {
      const { EmailEditorComponent } = await import('utils-lib');
    }

    if (!isNil(this.data.templateId)) {
      const jsonLoadObj = JSON.parse(this.template.jsonData);
      this.emailEditor.editor.loadDesign(jsonLoadObj);
    }
    //  else {
    //   this.emailEditor.editor.loadDesign();
    // }                                                        //// angular migration

    this.emailEditor.editor.registerCallback('image', (file: any, done: (url: string) => void) => {
      this.handleImageUpload(file, done);
    });
  }

  handleImageUpload(file: any, done: any) {
    this.displayImg(file.accepted[0]);
    done({ progress: 100, url: this.imgURL });
  }

  loadMergeTags() {
    this.mergeTags = this.template.mergeTags;
    this.tagsLoaded = true;
  }

  tools() {
    return {};
  }
  saveTemplate(): void {
    this.exportEmailTemplate();
  }

  exportEmailTemplate(): void {
    this.emailEditor.editor.exportHtml(
      (data: any) => {
        this.processTemplateData(data);
      },
      {
        cleanup: true,
      },
    );
  }
  processTemplateData(data: any) {
    if (this.isNewTemplate()) {
      this.resetTemplate();
    }

    this.template.jsonData = JSON.stringify(data.design);
    this.template.htmlData = data.html;
    this.template.creationDate = Date.now();
    this.template.relatedTo =
      this.data.type === 'CUSTOMIZED'
        ? MailingTemplateRelatedToEnum.CUSTOMIZED
        : MailingTemplateRelatedToEnum.NOTIFICATION;

    this.saveOrUpdateTemplate();
  }

  isNewTemplate(): boolean {
    return (
      isNil(this.data.templateId) || (this.template.isGallery && this.template.relatedTo === 'CUSTOMIZED')
    );
  }

  resetTemplate() {
    const { name, mergeTags } = this.template;
    this.template = new Template();
    this.template.name = name;
    this.template.mergeTags = mergeTags;
  }

  saveOrUpdateTemplate() {
    this.templateService.createOrUpdateTemplate(this.template).subscribe(() => {
      this.dataChangeEvent.emit({ change: true });
      this.closeEvent.emit();
    });
  }

  options(): any {
    this.mergeTagsObject = {};
    if (this.mergeTags.length > 0) {
      for (let tag of this.mergeTags) {
        this.mergeTagsObject[tag.tagValue] = {
          name: tag.tagName,
          value: `{{${tag.tagValue}}}`,
        };
      }
    }
    return {
      mergeTags: this.mergeTagsObject,
      features: {
        stockImages: {
          enabled: false,
        },
        undoRedo: false,
        textEditor: {
          cleanPaste: false,
        },
      },
    };
  }

  displayImg(file: File) {
    let reader = new FileReader();
    this.imagePath = file;
    reader.readAsDataURL(file);
    reader.onload = (_event) => {
      this.imgURL = reader.result;
    };
  }

  appearance() {
    return {
      theme: 'light',
      // theme: isDarkMode?"dark":"light",
      panels: {
        tools: {
          dock: 'right',
        },
      },
    };
  }

  cancel() {
    this.closeEvent.emit();
  }
}
