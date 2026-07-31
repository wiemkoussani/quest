import {
  AfterViewInit,
  Component,
  EventEmitter,
  HostBinding,
  Input,
  OnInit,
  Output,
  Type,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import {
  FieldsetSchema,
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
  FormSchema,
} from '../../../../../../models/form-schema';
import { FieldsetEditWindowComponent } from './fieldset-edit-window/fieldset-edit-window.component';
import { FieldsetElementService } from '../../../../../../services/template/containersElement/fieldset-element.service';
import { FormBuilderService } from '../../../../../../services/form-builder.service';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_DELIVERABLE } from 'window-lib';
import { AddFromCalculatedMetricComponent } from '../../../add-from-calculated-metric/add-from-calculated-metric.component';
import { LARGE } from 'utils-lib';

import { CatalogListComponent } from '../../../../../catalog/catalog-list/catalog-list.component';
import { CATALOG_CONFIG } from '../../../../../../config/catalog-config';
import { isUndefined } from 'lodash';
import {
  CdkDrag,
  CdkDragDrop,
  CdkDragMove,
  CdkDropList,
  CdkDropListGroup,
  moveItemInArray,
} from '@angular/cdk/drag-drop';
import { ViewportRuler } from '@angular/cdk/overlay';

@Component({
  selector: 'app-fieldset-template-element',
  templateUrl: './fieldset-template-element.component.html',
  styleUrls: ['./fieldset-template-element.component.css'],
  providers: [FieldsetElementService],
})
export class FieldsetTemplateElementComponent implements OnInit, FormElement, AfterViewInit {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  @ViewChild('viewContainerRef', { read: ViewContainerRef, static: true }) viewContainerRef: ViewContainerRef;
  editWindowComponentType: Type<FormElementEditWindow> = FieldsetEditWindowComponent;
  @Input() schema: FormElementSchema = new FieldsetSchema();
  stringToComponentTypeMap: Map<string, Type<FormElement>>;
  renderMode: boolean = false;
  @Input() templateSchema: FormSchema;
  data: any;

  @ViewChild(CdkDropListGroup, { static: false }) listGroup: CdkDropListGroup<CdkDropList>;
  // @ViewChild(CdkDropList,{ static: false}) placeholder: CdkDropList;

  @Output() onOpenEditWindow: EventEmitter<any> = new EventEmitter();
  @Output() onDeleteTemplateElement: EventEmitter<any> = new EventEmitter();

  public target: CdkDropList;
  public targetIndex: number;
  public source: CdkDropList;
  public sourceIndex: number;
  public dragIndex: number;
  public activeContainer;

  constructor(
    public elementService: FieldsetElementService,
    private formBuilderService: FormBuilderService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private viewportRuler: ViewportRuler,
  ) {
    this.stringToComponentTypeMap = this.elementService.getMap();

    this.target = null;
    this.source = null;
  }
  ngOnInit() {
    this.formBuilderService.setTemplateSchema(this.templateSchema);
  }

  ngAfterViewInit() {
    // let phElement = this.placeholder.element.nativeElement;
    // phElement.style.display = 'none';
    // phElement.parentElement.removeChild(phElement);
  }

  addMetricFromCatalog($event?) {
    let windowConf = { ...CATALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.Catalog;
    $event.stopPropagation();
    const selectedMetrics = this.schema.components
      .filter((schema) => !isUndefined(schema.data))
      .map((schema) => schema.data);
    const data = { isEditable: false, selectedMetrics };
    this.windowService.openWindowDeprecated(CatalogListComponent, data, windowConf).then((window) =>
      window.onDataChange.subscribe((metrics) => {
        this.injectMetrics(
          metrics.filter((metric) => !selectedMetrics.some((selectedMetric) => selectedMetric.id == metric.id)),
        );
        this.removeMetrics(metrics);
      }),
    );
  }
  addCalculatedMetric($event?) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addCalculatedMetric;
    $event.stopPropagation();
    console.log(this.templateSchema);
    console.log(this.schema);
    const suggestionList: { key: string; label: string }[] = this.extractSuggestionListFromTemplateSchema(
      this.templateSchema,
    );
    console.log({ suggestionList });
    this.windowService
      .openWindowDeprecated(
        AddFromCalculatedMetricComponent,
        { suggestionList, existentLabel: this.schema.components.map((schema) => schema.label) },
        this.windowConfigService.createConfig(windowConf, 'Add from calculated metric'),
      )
      .then((window) => window.onDataChange.subscribe((schema) => this.schema.components.push(schema)));
  }

  drop(event: CdkDragDrop<string[]>) {
    moveItemInArray(this.schema.components, event.previousIndex, event.currentIndex);
  }

  /** Determines the point of the page that was touched by the user. */
  getPointerPositionOnPage(event: MouseEvent | TouchEvent) {
    // `touches` will be empty for start/end events so we have to fall back to `changedTouches`.
    const point = __isTouchEvent(event) ? event.touches[0] || event.changedTouches[0] : event;
    const scrollPosition = this.viewportRuler.getViewportScrollPosition();

    return {
      x: point.pageX - scrollPosition.left,
      y: point.pageY - scrollPosition.top,
    };
  }

  CRDHandler($childSchema) {
    if ($childSchema.type == 'DECIMAL') {
      const { response, formula } = FormBuilderService.isDependency($childSchema.key, this.templateSchema);
      if (response) {
        this.confirmationDialogService.displayAlertModal(
          `You can not delete <b>${$childSchema.label}</b> because is used in <b>${formula}</b>'s formula. Please delete formula first.`,
        );
        return;
      }
    }
    const index = this.schema.components.indexOf($childSchema);
    this.schema.components.splice(index, 1);
  }

  emitEdit($event: MouseEvent) {
    $event.stopPropagation();
    this.onOpenEditWindow.emit();
  }

  emitDelete($event: MouseEvent) {
    $event.stopPropagation();
    this.onDeleteTemplateElement.emit();
  }

  private injectMetrics(metrics: any[]) {
    return metrics.map((metric, index) => {
      const elementSchema: FormElementSchema = this.formBuilderService.metricSchemaFactory(
        metric.reportingFormat,
        index,
      );
      elementSchema.data = metric;
      elementSchema.label = elementSchema.data.name;
      this.schema.components.push(elementSchema);
      // this.formBuilderService.renderOneBuildingMode(elementSchema, this.schema, this.viewContainerRef, this.elementService.getMap())
      //     .then(componentRef => {
      //       this.schema.components.push(componentRef.instance.schema);
      //     });
    });
  }

  private removeMetrics(metrics: any[]) {
    const selectedSchema = this.schema.components.filter((schema) => !isUndefined(schema.data));
    const schemaToRemove = selectedSchema.filter(
      (selectedSchema) => !metrics.some((metric) => metric.id == selectedSchema.data.id),
    );
    console.log({ schemaToRemove });
    const metricsToRemove = [];
    schemaToRemove.map((schema) => {
      if (FormBuilderService.isDependency(schema.key, this.templateSchema).response) {
        this.confirmationDialogService.displayAlertModal(
          `${schema.label} is used in formula. Please delete formula first.`,
        );
      } else {
        metricsToRemove.push(schema.data);
      }
    });
    const metricToRemoveIndexes = metricsToRemove.map((metricToRemove) => {
      return this.schema.components.findIndex(
        (schema) => !isUndefined(schema.data) && schema.data.id == metricToRemove.id,
      );
    });
    metricToRemoveIndexes.sort();
    let removedMetricsTotal = 0;
    metricToRemoveIndexes.forEach((index) => {
      this.schema.components.splice(index - removedMetricsTotal, 1);
      removedMetricsTotal++;
    });
  }

  private extractSuggestionListFromTemplateSchema(templateSchema: FormSchema): { key: string; label: string }[] {
    let suggestionTempList: any[] = [];
    templateSchema.components.map((fieldsetSchema) =>
      fieldsetSchema.components
        .filter((schema) => schema.type == 'DECIMAL')
        .map((schema) =>
          suggestionTempList.push({
            suggestion: { key: schema.key, label: schema.label, id: schema.data?.id },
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
          id: suggestion.suggestion.id,
        });
      } else {
        result.push({
          key: suggestion.suggestion.key,
          label: suggestion.suggestion.label,
          id: suggestion.suggestion.id,
        });
      }
    });
    return result;
  }

  private isUniqueSuggestion(label: string, suggestionList: any[]) {
    return suggestionList.filter((suggestion) => suggestion.suggestion.label == label).length == 1;
  }
}

/** Determines whether an event is a touch event. */
function __isTouchEvent(event: MouseEvent | TouchEvent): event is TouchEvent {
  return event.type.startsWith('touch');
}

function __isInsideDropListClientRect(dropList: CdkDropList, x: number, y: number) {
  const { top, bottom, left, right } = dropList.element.nativeElement.getBoundingClientRect();
  return y >= top && y <= bottom && x >= left && x <= right;
}
