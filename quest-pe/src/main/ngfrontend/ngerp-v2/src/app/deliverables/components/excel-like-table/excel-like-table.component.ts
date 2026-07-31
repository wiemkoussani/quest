import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { MetricValue } from '../../models/metric-value';
import { NAVIGATION_DIRECTION } from '../../models/Enumerations/navigation-direction.enum';
import {
  ConfirmationDialogService,
  WindowService,
  WindowConfigService,
  Window,
  INTRO_CONFIG_DELIVERABLE,
} from 'window-lib';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { DomHandler } from 'primeng/dom';

import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';
import { noop } from 'rxjs';
import { MetricExcelLikeUtilsService } from '../../services/metric-excel-like-utils.service';
import { MetricsTypeEnum } from '../../models/Enumerations/metric.type.enum';
import { isNil, isUndefined } from 'lodash';
import { Table } from 'primeng/table';
import { OverlayPanel } from 'primeng/overlaypanel';
import { MetricMapReadAtPipe } from '../../pipes/metric-map-read-at.pipe';
import { ReviewDetailsComponent } from '../review-details/review-details.component';
import { SMALL, LARGE } from 'utils-lib';
import { MetricReviewsService } from '../../services/metric-reviews.service';
import { Review } from '../../models/review';
import { SubmitTemplateDataComponent } from '../templates/submit-template-data/submit-template-data.component';

@Component({
  selector: 'app-excel-like-table',
  templateUrl: './excel-like-table.component.html',
  styleUrls: ['./excel-like-table.component.css'],
})
export class ExcelLikeTableComponent extends Window implements OnInit {
  @ViewChild('MetricsTable', { static: true }) table: Table;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  @Input() dependencies: any;

  metrics: any[] = [];
  metricsMap: Map<string, MetricValue[]> = new Map();
  headers: any[] = [];
  data: any;
  currencies: any[] = [];
  units: any[];

  allInvalidCells: string[] = [];
  ID: string;
  suggestions: any;
  NAVIGATION_DIRECTION = NAVIGATION_DIRECTION;
  selectedCategory: any = null;
  listIdentifiers: string[] = [];
  crossFormulaMetricList: MetricValue[] = [];
  definitions: any[];
  definition: any;
  rowGroupMetadata: any;
  expandedRows: any = {};

  constructor(
    private metricInstanceService: MetricInstanceService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private domHandler: DomHandler,
    private metricMapReadAtPipe: MetricMapReadAtPipe,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private metricReviewsService: MetricReviewsService,
  ) {
    super();
    this.ID = MetricExcelLikeUtilsService.generateID();
  }

  ngOnInit() {
    this.metricInstanceService.getReviewsByMetricTemplateInstance(this.data.metricId).subscribe((reviews) => {
      this.dependencies = this.convertToExcelLikeTableDependencies(reviews);
      this.metrics = this.dependencies.metrics;
      this.metricsMap = this.dependencies.metricsMap;
      this.headers = this.dependencies.headers;
      this.currencies = this.dependencies.currencies;
      this.units = this.dependencies.units;
      this.updateRowGroupMetaData();
      this.expandAllGroups();
    });
  }

  expandAllGroups() {
    this.metrics.forEach((metric) => {
      this.expandedRows[metric.group] = true;
    });
  }

  compressAllGroups() {
    this.metrics.forEach((metric) => {
      this.expandedRows[metric.group] = false;
    });
  }

  fillHeadersAndMetrics(dependencies: any) {
    let index: number = 0;
    dependencies.headers = Array.from(dependencies.metricsMap.keys()).filter((key) => key != '');
    let metricsByTemplate: Map<string, string[]> = new Map();
    let groupsByTemplate: Map<string, string[]> = new Map();
    dependencies.metricsMap.forEach((value, key) => {
      value.map((metric) => {
        !metricsByTemplate.has(metric.template) ? metricsByTemplate.set(metric.template, []) : noop();
        !groupsByTemplate.has(metric.template) ? groupsByTemplate.set(metric.template, []) : noop();
        if (!groupsByTemplate.get(metric.template).includes(metric.group)) {
          let rowGroupObj: any = { groupIndicator: metric.group };
          dependencies.metrics.push(rowGroupObj);
          groupsByTemplate.get(metric.template).push(metric.group);
        }
        if (!metricsByTemplate.get(metric.template).includes(metric.label)) {
          let rowObj: any = {
            template: metric.template,
            metric: metric.label,
            duplicate: false,
            dataId: metric.templateDataId,
            period: key,
            hasFormula: metric.hasFormula,
            group: metric.group,
            key: metric.key,
            definitions: metric.definitions,
            required: metric.required,
          };
          dependencies.metrics.push(rowObj);
          metricsByTemplate.get(metric.template).push(metric.label);
          metric.index = index; //
          index++; //
        } else {
          if (
            dependencies.metrics.some(
              (row) => row.template == metric.template && row.metric == metric.label && row.period == key,
            )
          ) {
            dependencies.metrics
              .filter((row) => row.template == metric.template && row.metric == metric.label && row.period == key)
              .map((metric) => (metric.duplicate = true));
            let rowObj: any = {
              template: metric.template,
              metric: metric.label,
              duplicate: true,
              dataId: metric.templateDataId,
              period: key,
              hasFormula: metric.hasFormula,
              group: metric.group,
              key: metric.key,
              definitions: metric.definitions,
              required: metric.required,
            };
            dependencies.metrics.push(rowObj);
          }
        }
      });
    });
  }

  hasMetricsByPeriod(header: any) {
    return this.metricsMap.get(header).length != 0 && header.length != 0;
  }

  getRowGroupLength() {
    return this.data.isGlobal || (!this.data.isGlobal && !this.headers.includes('At Entry'))
      ? this.headers.length + 2
      : this.headers.length + 1;
  }

  hasDefinition(rowData: any): boolean {
    if (isNil(rowData.definitions)) {
      return false;
    } else if (isNil(rowData.definitions[0]) || isNil(rowData.definitions[1])) {
      return false;
    } else if (rowData.definitions[0].definition == '' || rowData.definitions[1].definition == '') {
      return false;
    }
    return rowData.definitions.length > 0;
  }

  hasHistory(rowData) {
    let history: string = null;
    Array.from(this.metricsMap.values()).map((metrics) =>
      metrics
        .filter((metric) => metric.label == rowData.metric && metric.template == rowData.template)
        .map((res) => (history = res.labelHistory)),
    );
    return history;
  }

  getHistory(rowData) {
    return `Previously called ${this.hasHistory(rowData)}`;
  }

  onKeyTab(col: number, row: number, event?) {
    let htmlElement: HTMLElement = undefined;
    let rowDebut: number = row + 1;
    while (isUndefined(htmlElement) && col <= this.listIdentifiers.length) {
      for (let i = rowDebut; i < this.metrics.length; i++) {
        if (
          (!isNil(this.getNgModel(this.metrics[i], this.headers[col]).value) && isUndefined(htmlElement)) ||
          (!isNil(this.getNgModel(this.metrics[i], this.headers[col]).templateDataId) &&
            isUndefined(htmlElement))
        ) {
          htmlElement = document.getElementById(`td-${this.ID}-${col}-${i}`);
          htmlElement.click();
          break;
        }
      }
      col++;
      rowDebut = 0;
      if (!isUndefined(htmlElement)) {
        break;
      }
    }
    this.table.editingCell = htmlElement;
  }

  updateValue(rowData, header) {
    const metricValue = this.getNgModel(rowData, header);
    this.metricInstanceService.saveMetricValue(metricValue).subscribe(() => {
      this.dataChangeEvent.emit({ valuesUpdated: true });
      this.ngOnInit();
    });
  }

  setNgModel(rowData, header, event, save = false) {
    ![MetricsTypeEnum.YES_NO, MetricsTypeEnum.DATE].includes(this.getNgModel(rowData, header).format)
      ? (this.getNgModel(rowData, header).value = event)
      : noop();
    let clone: MetricValue = null;
    if (this.getNgModel(rowData, header).format == MetricsTypeEnum.DATE) {
      clone = Object.assign(new MetricValue(), this.getNgModel(rowData, header));
      clone.value.setHours(23, 0, 0, 0);
      clone.value = JSON.stringify(clone.value).substring(1, JSON.stringify(clone.value).length - 1);
    }
    if (this.getNgModel(rowData, header).format == MetricsTypeEnum.DECIMAL) {
      this.getNgModel(rowData, header).value =
        this.getNgModel(rowData, header).value == null ? null : this.getNgModel(rowData, header).value;
    }
    const metricValue = isNil(clone) ? this.getNgModel(rowData, header) : clone;
    if (
      metricValue.required &&
      (metricValue.value == null || (metricValue.value == '' && metricValue.key.includes('TEXT')))
    ) {
      this.allInvalidCells.push(rowData.key + header);
    } else {
      this.allInvalidCells = this.allInvalidCells.filter((el) => el != rowData.key + header);
      if (save)
        this.metricInstanceService.saveMetricValue(metricValue).subscribe(() => {
          /*
            //         let formulaToBeUpdated = this.metricsMap.get(header).filter(metric => metric.formulaMembersKeys.includes(this.getNgModel(rowData, header).key));
            //         formulaToBeUpdated = [...formulaToBeUpdated, ...this.metricsHasCrossFormula];
            //         formulaToBeUpdated.map((formulaMetric) => {
            //             this.metricInstanceService.updateMetricFormula(formulaMetric).subscribe(
            //                 (res) => {
            //                     if (MetricExcelLikeUtilsService.hasCrossFormula(formulaMetric)) {
            //                         this.metricsHasCrossFormula.find(metric => metric.key == formulaMetric.key).value = res.value;
            //                     } else {
            //                         this.metricsMap.get(header)[this.metricsMap.get(header).indexOf(formulaMetric)].value = res.value;
            //                     }
            //                 }
            //             );
            //         });
                */
        });
    }
  }

  onPaste(event, header, index) {
    let clipboardData = event.clipboardData;
    let pastedText: string = clipboardData.getData('text');
    let values: string[] = pastedText.trim().split('\n');
    let row: number = index;
    let col: number = this.headers.indexOf(header);
    let entriesMap: Map<number, any[]> = new Map();
    let firstRowColIndex = 0;
    while (pastedText.indexOf('\t') == 0) {
      let valueObj: any = { value: 0, index: firstRowColIndex };
      entriesMap.set(firstRowColIndex, [valueObj]);
      firstRowColIndex++;
      pastedText = pastedText.replace('\t', '');
    }
    values.map((rowValue, index) => {
      rowValue.split('\t').map((value, ind) => {
        if (value != '' || (value == '' && ind == 0)) {
          let valueObj: any = { value: value.trim(), index: index == 0 ? firstRowColIndex + ind : ind };
          isNil(entriesMap.get(index))
            ? entriesMap.set(index, [valueObj])
            : entriesMap.get(index).push(valueObj);
        }
      });
    });
    entriesMap.forEach((values, key) => {
      values.map((value) => {
        let targetCol = this.headers[col + value.index];
        if (!isNil(this.getNgModel(this.metrics[row + key], targetCol))) {
          if (this.getNgModel(this.metrics[row + key], targetCol).format == MetricsTypeEnum.DATE) {
            let dateParts = value.value.split('/');
            let dateObject = new Date(+dateParts[2], +dateParts[1] - 1, +dateParts[0]);
            this.getNgModel(this.metrics[row + key], targetCol).value = dateObject;
          } else {
            this.getNgModel(this.metrics[row + key], targetCol).value = value.value;
          }
          let clone: MetricValue = null;
          if (this.getNgModel(this.metrics[row + key], targetCol).format == MetricsTypeEnum.DATE) {
            clone = Object.assign(new MetricValue(), this.getNgModel(this.metrics[row + key], targetCol));
            clone.value.setHours(23, 0, 0, 0);
            clone.value = JSON.stringify(clone.value).substring(1, JSON.stringify(clone.value).length - 1);
          }
          this.metricInstanceService
            .saveMetricValue(isNil(clone) ? this.getNgModel(this.metrics[row + key], targetCol) : clone)
            .subscribe((_) => {
              //console.log('metric updated')
            });
        }
      });
    });
  }

  navigate(col: number, row: number, direction: NAVIGATION_DIRECTION, event?) {
    let eltTd: HTMLElement = undefined;
    let hasUnit: Boolean = false;
    let mutable: Boolean = false;
    let format: MetricsTypeEnum = null;
    let colDebut: number = [NAVIGATION_DIRECTION.RIGHT, NAVIGATION_DIRECTION.LEFT].includes(direction)
      ? direction == NAVIGATION_DIRECTION.RIGHT
        ? col + 1
        : col - 1
      : col;
    let rowDebut: number = [NAVIGATION_DIRECTION.UP, NAVIGATION_DIRECTION.DOWN].includes(direction)
      ? direction == NAVIGATION_DIRECTION.UP
        ? row - 1
        : row + 1
      : row;
    if (direction == NAVIGATION_DIRECTION.RIGHT || direction == NAVIGATION_DIRECTION.DOWN) {
      while (isUndefined(eltTd) && rowDebut <= this.metrics.length) {
        for (let i = colDebut; i < this.headers.length; i++) {
          if (
            !isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).templateDataId) &&
            isUndefined(eltTd)
          ) {
            eltTd = document.getElementById(`td-${this.ID}-${i}-${rowDebut}`);
            format = this.getNgModel(this.metrics[rowDebut], this.headers[i]).format;
            hasUnit = !isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).unit);
            mutable = this.getNgModel(this.metrics[rowDebut], this.headers[i]).mutable;
          }
        }
        rowDebut++;
        colDebut = 0;
      }
    } else if (direction == NAVIGATION_DIRECTION.LEFT || direction == NAVIGATION_DIRECTION.UP) {
      while (isUndefined(eltTd) && rowDebut >= 0) {
        for (let i = colDebut; i >= 0; i--) {
          if (
            !isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).templateDataId) &&
            isUndefined(eltTd)
          ) {
            eltTd = document.getElementById(`td-${this.ID}-${i}-${rowDebut}`);
            format = this.getNgModel(this.metrics[rowDebut], this.headers[i]).format;
            hasUnit = !isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).unit);
            mutable = this.getNgModel(this.metrics[rowDebut], this.headers[i]).mutable;
          }
        }
        rowDebut--;
        colDebut = this.headers.length - 1;
      }
    }
    if (!isNil(eltTd)) {
      DomHandler.addClass(eltTd, 'ui-editing-cell');
      this.table.editingCell = eltTd;
      setTimeout(() => {
        if (format == MetricsTypeEnum.DECIMAL) {
          this.table.el.nativeElement.domHandler.invokeElementMethod(
            hasUnit
              ? this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild
              : this.table.editingCell.firstElementChild.firstElementChild,
            'focus',
          );
        } else if (format == MetricsTypeEnum.SELECTION || format == MetricsTypeEnum.DATE) {
          this.table.el.nativeElement.domHandler.invokeElementMethod(
            this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild,
            'focus',
          );
        } else if (format == MetricsTypeEnum.YES_NO) {
          this.table.el.nativeElement.domHandler.invokeElementMethod(
            this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild
              .firstElementChild.firstElementChild,
            'focus',
          );
        }
      }, 50);
    }
  }

  searchUnit(rowData, header, index) {
    this.getNgModel(rowData, header).currencyUnit
      ? (this.suggestions = [...this.currencies])
      : (this.suggestions = [...this.units]);
  }

  setNgModelUnit(rowData, header, event) {
    this.getNgModel(rowData, header).unit = event;
    this.metricInstanceService.saveMetricUnit(this.getNgModel(rowData, header)).subscribe(() => {
      this.dataChangeEvent.emit();
    });
  }

  search(event: any, rowData, header, index) {
    let aux: any[] = this.getNgModel(rowData, header).suggestions.filter((opt) =>
      opt.toLowerCase().includes(event.query.toLowerCase()),
    );
    this.suggestions = [...aux];
  }

  clear(rowData, header, index) {
    this.metricInstanceService.saveMetricValue(this.getNgModel(rowData, header)).subscribe();
  }

  getNgModel(rowData, header) {
    return this.metricMapReadAtPipe.transform(this.metricsMap, rowData, header);
  }

  setDefinition(entity: any) {
    this.definitions =
      isNil(entity.definitions) ||
      (!isNil(entity.definitions) && entity.definitions.length == 0)
        ? null
        : entity.definitions;
    this.definition = this.definitions.find((def) => def.definition != null && def.definition != '');
    if (this.definitions.filter((def) => def.definition != '').length > 1) {
      this.definition.multipleLang = true;
    }
  }

  toggle(event, entity: any) {
    this.setDefinition(entity);
    this.op.toggle(event);
  }

  openAddNewReviewWindow() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addnewReview;
    this.windowService
      .openWindowDeprecated(
        ReviewDetailsComponent,
        null,
        this.windowConfigService.createConfig(windowConf, `New Review`),
      )
      .then((window) => {
        window.onDataChange.subscribe((dateAndDescription) => {
          const review: Review = {
            id: null,
            templateData: {
              id: null,
              submission: null,
              templateInstanceId: this.data.templateInstanceId,
              schema: null,
              scenarioPeriod: null,
              templateName: null,
            },
            date: dateAndDescription.date,
            description: dateAndDescription.description,
          };
          this.metricReviewsService.addNewReview(this.data.metricId, review).subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Review added successfully',
              'Success',
            );
            this.ngOnInit();
            this.dataChangeEvent.emit({ valuesUpdated: true });
          });
        });
      });
  }

  delete(header: any) {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to delete this review?').subscribe(() => {
      this.metricReviewsService.deleteReview(this.getReviewIdFromFirstMetric(header)).subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Review deleted successfully',
          'Success',
        );
        this.ngOnInit();
        this.dataChangeEvent.emit({ valuesUpdated: true });
      });
    });
  }

  openTemplateWindow(header: any) {
    this.metricReviewsService.getReviewById(this.getReviewIdFromFirstMetric(header)).subscribe((review) => {
      console.log({ review });
      const data = {
        templateSchema: JSON.parse(review.templateData.schema),
        submission: review.templateData.submission,
        displayMode: !isNil(review.metricTemplateInstance.templateInstance.displayMode)
          ? review.metricTemplateInstance.templateInstance.displayMode
          : 'FULLGROUP_HALFMETRIC',
        companyId: review.metricTemplateInstance.company.id,
        metricTemplateInstanceId: review.metricTemplateInstance.id,
        editReview: true,
        review,
      };
      return this.windowService
        .openWindowDeprecated(
          SubmitTemplateDataComponent,
          data,
          this.windowConfigService.createConfig(
            LARGE,
            `EDIT REVIEW OF ${review.metricTemplateInstance.company.shortName}  ${review.metricTemplateInstance.period.identifier} - ${review.metricTemplateInstance.templateDto.name}`,
          ),
        )
        .then((window) => {
          window.onDataChange.subscribe((res) => {
            // metric.templateInstanceData = res;
            // metric.templateInstanceData.templateInstanceId = metric.templateInstanceId;
            const review: any = { templateData: res, date: res.review.date, description: res.review.description };
            review.templateData.templateInstanceId = review.templateData.review.templateData.templateInstanceId;
            review.templateData.id = review.templateData.review.templateData.id;
            this.metricReviewsService.updateReview(res.review.id, review).subscribe((res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Review updated successfully',
                'Success',
              );
              this.ngOnInit();
              this.dataChangeEvent.emit();
            });
          });
        });
    });
  }

  recalculateFormula(event, rowData, header) {
    event.stopPropagation();
    const metric: MetricValue = this.getNgModel(rowData, header);
    this.metricInstanceService.reCalculateFormula(metric).subscribe(() => this.ngOnInit());
  }

  updateRowGroupMetaData() {
    this.metrics = this.metrics.filter((metric) => {
      return metric.groupIndicator == undefined;
    });
    this.rowGroupMetadata = {};
    if (this.metrics) {
      for (let i = 0; i < this.metrics.length; i++) {
        let rowData = this.metrics[i];
        let group = rowData.group;
        if (i == 0) {
          this.rowGroupMetadata[group] = { index: 0, size: 1 };
        } else {
          let previousRowData = this.metrics[i - 1];
          let previousRowGroup = previousRowData.group;
          if (group === previousRowGroup) this.rowGroupMetadata[group].size++;
          else this.rowGroupMetadata[group] = { index: i, size: 1 };
        }
      }
    }
  }

  private convertToExcelLikeTableDependencies(res: any) {
    const dependencies = { metrics: [], metricsMap: new Map(), headers: [], data: {}, currencies: [], units: [] };
    dependencies.headers = [];
    dependencies.metrics = [];
    dependencies.metricsMap.clear();
    Object.keys(res).forEach((id) => {
      const dateToReview = res[id];
      dependencies.metricsMap.set(Object.keys(dateToReview)[0], dateToReview[Object.keys(dateToReview)[0]]);
    });
    dependencies.metricsMap = new Map(
      [...dependencies.metricsMap].sort((a, b) => {
        const aa = a[0].split('/').reverse().join(),
          bb = b[0].split('/').reverse().join();
        return aa < bb ? -1 : aa > bb ? 1 : 0;
      }),
    );
    this.fillHeadersAndMetrics(dependencies);
    return dependencies;
  }

  private getReviewIdFromFirstMetric(header: any): number {
    let metrics = null;
    this.metricsMap.forEach((value, key) => {
      if (key == header) {
        metrics = value;
      }
    });
    return metrics[0].reviewId;
  }
}
