import { Component, EventEmitter, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { Template } from '../../../models/template';
import { FieldsetSchema, FormElementSchema, FormSchema, Formula, FormulaMember } from '../../../models/form-schema';
import { TemplateService } from '../../../services/template.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FormBuilderService } from '../../../services/form-builder.service';
import { RootElementService } from '../../../services/template/containersElement/root-element.service';
import { LARGE } from 'utils-lib';

import { TemplateRendererComponent } from '../template-renderer/template-renderer.component';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { TemplateRepresentationDto } from 'src/app/deliverables/models/template-representation-dto';
import { isNil } from 'lodash';
import { CdkDragDrop, moveItemInArray } from '@angular/cdk/drag-drop';
import { MetricService } from 'src/app/deliverables/services/metric-service.service';
import { key } from 'flatpickr/dist/types/locale';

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
  enableOverwrite: boolean = true;
  constructor(
    private templateService: TemplateService,
    private globalMessageService: GlobalMessageService,
    private formBuilderService: FormBuilderService,
    private containerService: RootElementService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private metricService: MetricService,
  ) {}
  ngOnInit() {
    this.templateService.getLastTemplateInstanceByTemplateId(this.data.template.id).subscribe(
      (template: Template) => {
        template.representation == null
          ? (this.templateSchema = new FormSchema())
          : (this.templateSchema = JSON.parse(template.representation));
        this.debugLog({ templateSchema44: this.templateSchema });
        this.updateFormulaExpressionLabel(this.templateSchema);
        this.debugLog({ templateSchema46: this.templateSchema });
        this.templateSchema.components.map((component) => {
          component.components.map((component) => {
            if (!isNil(component.data))
              this.metricService.getLastMetricDefinitionById(component.data.id).subscribe((res) => {
                component.data.definitions = res;
              });
          });
        });
        this.lastTemplateInstanceId = template.id;
      },
      (error) => {
        console.log('%c (info) New template, No related instance found', 'color: black; font-size: 12px');
      },
    );
  }

  private updateFormulaExpressionLabel(templateSchema: FormSchema) {
    const keyToLabel: Map<string, string> = new Map<string, string>();
    this.populateMap(templateSchema, keyToLabel);
    // this.useMapToUpdateFormulaExpressionSchema(templateSchema, keyToLabel);
  }

  private populateMap(templateSchema: FormSchema, keyToLabel: Map<string, string>) {
    templateSchema.components.forEach((containerSchema) => {
      containerSchema.components
        .filter((elementSchema) => elementSchema.type == 'DECIMAL')
        .forEach((decimalSchema) => {
          keyToLabel.set(decimalSchema.key, decimalSchema.label);
        });
    });
  }
  addIndicatorGroup() {
    let initLabel = `New indicator group`;
    let index = 1;
    while (this.templateSchema.components.some((fieldsetSchema) => initLabel == fieldsetSchema.label)) {
      initLabel = `New indicator group ${index}`;
      index++;
    }
    this.templateSchema.components.push(new FieldsetSchema(initLabel));
    // this.formBuilderService.renderOneBuildingMode(new FieldsetSchema(initLabel), this.templateSchema, this.templateSchemaViewContainerRef, this.containerService.getMap())
    //     .then(componentRef => {this.templateSchema.components.push(componentRef.instance.schema); componentRef.instance.templateSchema = this.templateSchema});
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    const templateRepresentation = JSON.stringify(this.templateSchema);
    let overrides: any[] = [];
    this.templateSchema.components.map((container) => {
      overrides = [
        ...overrides,
        ...container.components
          .filter((component: any) => component.override == 'true')
          .map((comp) => {
            let aux: FormElementSchema = Object.assign({}, comp);
            delete aux.override;
            return JSON.stringify(aux);
          }),
      ];
    });
    const dto: TemplateRepresentationDto = new TemplateRepresentationDto();
    dto.representation = templateRepresentation;
    dto.overrides = overrides;
    dto.enableOverwrite = this.enableOverwrite;
    this.templateService.saveTemplateRepresentation(this.data.template.id, dto).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'New template saved',
        'Success',
      );
    });
  }
  preview() {
    this.windowService.openWindowDeprecated(
      TemplateRendererComponent,
      {
        templateSchema: this.templateSchema,
        templateId: this.data.template.id,
        displayMode: !isNil(this.data.template.displayMode)
          ? this.data.template.displayMode
          : 'FULLGROUP_HALFMETRIC',
      },
      this.windowConfigService.createConfig(LARGE, 'Preview'),
    );
  }
  drop(event: CdkDragDrop<string[]>) {
    moveItemInArray(this.templateSchema.components, event.previousIndex, event.currentIndex);
  }
  CRDHandler($childSchema: FormElementSchema) {
    let msg = '';
    $childSchema.components.forEach((metricSchema) => {
      if (metricSchema.type == 'DECIMAL') {
        const { response, formula } = FormBuilderService.isDependency(metricSchema.key, this.templateSchema);
        if (response) {
          msg += `You can not delete <b> ${metricSchema.label} </b> because is used in <b> ${formula} </b>'s formula. Please delete formula first. <br><br>`;
          return;
        }
      }
    });
    if (msg != '') {
      this.confirmationDialogService.displayAlertModal(msg);
    } else {
      const index = this.templateSchema.components.indexOf($childSchema);
      this.templateSchema.components.splice(index, 1);
    }
  }
  debugLog(obj) {
    console.log(JSON.parse(JSON.stringify(obj)));
  }
}
