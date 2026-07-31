import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  Type,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { FormElement, FormElementSchema, FormElementWrapper } from '../../../../models/form-schema';
import { SMALL, LARGE } from 'utils-lib';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_DELIVERABLE } from 'window-lib';
import { MetricTagComponent } from '../elements/leafs/metric-tag/metric-tag.component';
import { isUndefined } from 'lodash';
import { AddFromCalculatedMetricComponent } from '../add-from-calculated-metric/add-from-calculated-metric.component';
import { ADD_SECTION_NAME_CONFIG } from '../../../../config/catalog-config';

@Component({
  selector: 'app-edit-wrapper',
  templateUrl: './edit-wrapper.component.html',
  styleUrls: ['./edit-wrapper.component.css'],
})
export class EditWrapperComponent implements OnInit, OnDestroy, OnChanges, FormElementWrapper {
  @ViewChild('childViewContainerRef', { read: ViewContainerRef, static: true }) childViewContainerRef: ViewContainerRef;
  @Input() componentRef: ComponentRef<FormElement>;
  @Output() onComponentRefDestruction = new EventEmitter();
  @Input() contentOnly: boolean = false;
  @Input() componentSchema: FormElementSchema;
  @Input() stringToComponentTypeMap: Map<string, Type<FormElement>>;
  @Input() templateSchema: FormElementSchema;
  @Input() containerSchema: FormElementSchema;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private cfr: ComponentFactoryResolver,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}
  ngOnInit() {}
  ngOnChanges(changes: SimpleChanges): void {
    this.childViewContainerRef.clear();
    if (this.componentSchema != undefined) {
      const isContainerElement = !isUndefined(this.componentSchema.components);
      if (isContainerElement) {
        const componentFactory = this.cfr.resolveComponentFactory(
          this.stringToComponentTypeMap.get(this.componentSchema.type),
        );
        const componentRef = this.childViewContainerRef.createComponent(componentFactory);
        componentRef.instance.schema = this.componentSchema;
        componentRef.instance.templateSchema = this.templateSchema;
        componentRef.instance.onOpenEditWindow.subscribe(() => this.openEditWindow());
        componentRef.instance.onDeleteTemplateElement.subscribe(() => this.deleteTemplateElement());
        this.componentRef = componentRef;
      } else {
        const metricTagComponentFactory = this.cfr.resolveComponentFactory(MetricTagComponent);
        const metricTagComponentRef = metricTagComponentFactory.create(this.childViewContainerRef.injector);
        const componentRef = this.cfr
          .resolveComponentFactory(this.stringToComponentTypeMap.get(this.componentSchema.type))
          .create(metricTagComponentRef.injector);
        componentRef.instance.schema = this.componentSchema;
        componentRef.instance.templateSchema = this.templateSchema;
        metricTagComponentRef.instance.onOpenEditWindow.subscribe(() => this.openEditWindow());
        metricTagComponentRef.instance.onDeleteTemplateElement.subscribe(() => this.deleteTemplateElement());
        metricTagComponentRef.instance.onEditFormula.subscribe(() => this.editFormulaExpression());
        metricTagComponentRef.instance._componentRef = componentRef;
        console.log({ metricTagComponentInstance: metricTagComponentRef.instance._componentRef });
        this.childViewContainerRef.insert(metricTagComponentRef.hostView);
        this.componentRef = metricTagComponentRef;
      }
    }
  }

  ngOnDestroy(): void {
    this.componentRef.destroy();
  }
  openEditWindow() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.editCatalog;
    console.log(this.componentRef.instance.schema.override);
    this.windowService
      .openWindowDeprecated(
        this.componentRef.instance.editWindowComponentType,
        {
          schema: this.componentRef.instance.schema,
          templateSchema: this.templateSchema,
          containerSchema: this.containerSchema,
        },
        this.windowConfigService.createConfig(windowConf, `Edit ${this.componentRef.instance.schema.type}`),
      )
      .then((window) =>
        window.onDataChange.subscribe((alteredSchema: FormElementSchema) => {
          Object.assign(this.componentRef.instance.schema, alteredSchema);
        }),
      );
  }
  deleteTemplateElement() {
    this.confirmationDialogService
      .displayConfirmModal(`Are you sure you want to delete <b> ${this.componentSchema.label} </b> ?`)
      .subscribe(() => {
        this.onComponentRefDestruction.emit(this.componentSchema);
      });

    // }
  }

  editFormulaExpression() {
    const data = {
      schema: this.componentRef.instance.schema,
      templateSchema: this.templateSchema,
      containerSchema: this.containerSchema,
    };
    console.log(data.schema);
    console.log(data.templateSchema);
    console.log(data.containerSchema);
    const suggestionList: { key: string; label: string }[] = this.extractSuggestionListFromTemplateSchema(
      data.templateSchema,
    );
    console.log({ suggestionList });
    this.windowService
      .openWindowDeprecated(
        AddFromCalculatedMetricComponent,
        {
          calculatedMetric: data.schema,
          suggestionList,
          existentLabel: data.containerSchema.components.map((schema) => schema.label),
        },
        this.windowConfigService.createConfig(LARGE, 'Add from calculated metric'),
      )
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          const schemaToUpdate = data.containerSchema.components.find((schema) => schema.key == res.key);
          Object.assign(schemaToUpdate, res);
        }),
      );
  }
  private extractSuggestionListFromTemplateSchema(templateSchema: FormElementSchema) {
    let suggestionTempList: any[] = [];
    templateSchema.components.map((fieldsetSchema) =>
      fieldsetSchema.components
        .filter((schema) => schema.type == 'DECIMAL')
        .map((schema) =>
          suggestionTempList.push({
            suggestion: { key: schema.key, label: schema.label },
            indicatorGroupLabel: fieldsetSchema.label,
          }),
        ),
    );
    let result: any[] = [];
    suggestionTempList.forEach((suggestion) => {
      if (!this.isUniqueSuggestion(suggestion.suggestion.label, suggestionTempList)) {
        result.push({
          key: suggestion.suggestion.key,
          label: `${suggestion.indicatorGroupLabel} ${suggestion.suggestion.label}`,
        });
      } else {
        result.push({ key: suggestion.suggestion.key, label: suggestion.suggestion.label });
      }
    });
    return result;
  }
  private isUniqueSuggestion(label: string, suggestionTempList: any[]) {
    return suggestionTempList.filter((suggestion) => suggestion.suggestion.label == label).length == 1;
  }
}
