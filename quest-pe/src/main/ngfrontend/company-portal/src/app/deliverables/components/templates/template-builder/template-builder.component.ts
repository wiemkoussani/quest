import { Component, EventEmitter, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { Template } from '../../../models/template';
import { FieldsetSchema, FormSchema } from '../../../models/form-schema';
import { TemplateService } from '../../../services/template.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FormBuilderService } from '../../../services/form-builder.service';
import { RootElementService } from '../../../services/template/containersElement/root-element.service';
import { WINDOW_CONFIG } from 'src/app/utils/config/config';
import { TemplateRendererComponent } from '../template-renderer/template-renderer.component';
import { WindowService, WindowConfigService } from 'window-lib';

@Component({
  selector: 'app-template-builder',
  templateUrl: './template-builder.component.html',
  styleUrls: ['./template-builder.component.css'],
  providers: [FormBuilderService, RootElementService],
})
export class TemplateBuilderComponent implements OnInit {
  data: { template: Template } = null;
  templateSchema: FormSchema = new FormSchema();
  @ViewChild('templateSchemaViewContainerRef', { read: ViewContainerRef, static: true })
  templateSchemaViewContainerRef: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  lastTemplateInstanceId: number;
  constructor(
    private templateService: TemplateService,
    private globalMessageService: GlobalMessageService,
    private formBuilderService: FormBuilderService,
    private containerService: RootElementService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}
  ngOnInit() {
    this.templateService.getLastTemplateInstanceByTemplateId(this.data.template.id).subscribe(
      (template: Template) => {
        template.representation == null
          ? (this.templateSchema = new FormSchema())
          : (this.templateSchema = JSON.parse(template.representation));
        this.formBuilderService.renderAllBuildingMode(
          this.templateSchema,
          this.templateSchemaViewContainerRef,
          this.containerService.getMap(),
        );
        this.lastTemplateInstanceId = template.id;
      },
      (error) => {
        console.log('%c (info) New template, No related instance found', 'color: black; font-size: 12px');
      },
    );
  }
  addIndicatorGroup() {
    let initLabel = `New indicator group`;
    let index = 1;
    while (this.templateSchema.components.some((fieldsetSchema) => initLabel == fieldsetSchema.label)) {
      initLabel = `New indicator group ${index}`;
      index++;
    }
    this.formBuilderService
      .renderOneBuildingMode(
        new FieldsetSchema(initLabel),
        this.templateSchema,
        this.templateSchemaViewContainerRef,
        this.containerService.getMap(),
      )
      .then((componentRef) => {
        this.templateSchema.components.push(componentRef.instance.schema);
        componentRef.instance.templateSchema = this.templateSchema;
      });
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    const templateRepresentation = JSON.stringify(this.templateSchema);
    this.templateService.saveTemplateRepresentation(this.data.template.id, templateRepresentation).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'New template saved',
        'Success',
      );
    });
  }
  preview() {
    this.windowService.openWindow(
      TemplateRendererComponent,
      { templateSchema: this.templateSchema, templateId: this.data.template.id },
      this.windowConfigService.createConfig(WINDOW_CONFIG, 'Preview'),
    );
  }
}
