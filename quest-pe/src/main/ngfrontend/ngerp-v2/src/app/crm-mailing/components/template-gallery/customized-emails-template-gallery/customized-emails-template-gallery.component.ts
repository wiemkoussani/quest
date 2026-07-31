import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { Template } from '../../../models/template';
import { TemplateService } from '../../../services/template/template.service';
import { WindowConfigService, WindowService, WindowUtil } from 'window-lib';
import { TemplateEditorComponent } from '../../template-editor/template-editor.component';
import { LARGE } from 'utils-lib';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { UnlayerConfigurationStepsComponent } from '../../unlayer-configuration-steps/unlayer-configuration-steps.component';
import { UnlayerTemplateGalleryComponent } from '../unlayer-template-gallery/unlayer-template-gallery.component';
import { TemplateGalleryComponent } from '../template-gallery.component';
import { UnlayerTemplateImportStepsComponent } from '../unlayer-template-import-steps/unlayer-template-import-steps.component';

@Component({
  selector: 'app-customized-emails-template-gallery',
  templateUrl: './customized-emails-template-gallery.component.html',
  styleUrls: ['./customized-emails-template-gallery.component.css'],
})
export class CustomizedEmailsTemplateGalleryComponent implements OnInit {
  templates: Template[] = [];
  jsonLoad: any;
  items: any;
  loading: boolean = true;

  constructor(
    private templateService: TemplateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
  ) {}

  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  ngOnInit(): void {
    this.initButtons();
    this.loadTemplates();
  }

  loadTemplates() {
    this.templateService.getTemplatesFromGalleryByType('CUSTOMIZED').subscribe((templates) => {
      this.templates = templates
        .sort((a, b) => a.id - b.id)
        .filter((template) => template.name.toLowerCase() !== 'blank');
      this.loading = false;
    });
  }

  blank() {
    this.openEditorWindow(null);
  }
  // oneColumn() {
  //   const selectedTemplate = this.templates.find((template) => template.name === 'One Column');
  //   this.openEditorWindow(selectedTemplate);
  // }
  // twoColumn() {
  //   const selectedTemplate = this.templates.find((template) => template.name === 'Two Column');
  //   this.openEditorWindow(selectedTemplate);
  // }
  // threeColumn() {
  //   const selectedTemplate = this.templates.find((template) => template.name === 'Three Column');
  //   this.openEditorWindow(selectedTemplate);
  // }
  // emailVerification() {
  //   const selectedTemplate = this.templates.find((template) => template.name === 'Email Verification');
  //   this.openEditorWindow(selectedTemplate);
  // }

  openEditorWindow(selectedTemplate: any) {
    const data = { templateId: !isNil(selectedTemplate) ? selectedTemplate.id : null, type: 'CUSTOMIZED' };
    this.windowService
      .openWindow(TemplateEditorComponent, data, this.windowConfigService.createConfig(LARGE, 'email editor'))
      .then((editorWindow) => {
        editorWindow.onDataChange.subscribe(() => {
          this.dataChangeEvent.emit({ change: true });
          this.closeEvent.emit();
        });
      });
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fa fa-cloud-upload',
        command: () => {
          this.openUnlayerTemplateListComponent();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fa fa-file-import',
        command: () => {
          this.openUnlayerTemplateImportStepsComponent();
        },
      },
    ];
  }

  private openUnlayerTemplateListComponent() {
    this.windowService.openWindow(
      TemplateGalleryComponent,
      'UNLAYER',
      this.windowConfigService.createConfig(
        {
          width: WindowUtil.percentageToWidth(65),
        },
        'Unlayer Template Gallery',
      ),
    );
  }

  private openUnlayerTemplateImportStepsComponent() {
    this.windowService.openWindow(
      UnlayerTemplateImportStepsComponent,
      'UNLAYER',
      this.windowConfigService.createConfig(
        {
          width: WindowUtil.percentageToWidth(65),
        },
        'Unlayer Template Import Steps',
      ),
    );
  }
}
