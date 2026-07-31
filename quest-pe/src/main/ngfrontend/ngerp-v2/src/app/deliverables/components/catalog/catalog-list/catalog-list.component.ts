import { Component, OnInit, Input, Output, EventEmitter, ViewChild, ViewContainerRef } from '@angular/core';
import { AddMetricComponent } from '../add-metric/add-metric.component';
import { TreeNode, MessageService } from 'primeng/api';
import { AddSectionNameComponent } from '../add-section-name/add-section-name.component';
import { MetricConverter } from '../../../converter/metric-converter';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_DELIVERABLE } from 'window-lib';
import { MetricService } from '../../../services/metric-service.service';
import { ADD_METRIC_CONFIG, ADD_SECTION_NAME_CONFIG, EDIT_SECTION_NAME_CONFIG } from '../../../config/catalog-config';
import { MetricSection } from '../../../models/metric-section';
import { Metric } from '../../../models/metric';
import { isUndefined, isNil } from 'lodash';
import { CatalogConfiguration } from '../../../models/catalog-configuration';
import { OverlayPanel } from 'primeng/overlaypanel';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { LARGE } from 'utils-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-catalog-list',
  templateUrl: './catalog-list.component.html',
  styleUrls: ['./catalog-list.component.css'],
})
export class CatalogListComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @ViewChild('op', { static: true }) op: OverlayPanel;
  catalog: any[];
  metricConverter: MetricConverter;
  selectedMetricsNode: TreeNode[];

  catalogConfig: CatalogConfiguration;
  filterWord: string = '';
  filtredCatalog: any[];
  definitions: any[] = null;
  startIndex: number;
  endIndex: number;
  rows: number;
  isLoading: boolean = false;
  componentName: any;
  private saveLocked: boolean = false;
  selectionKeys: { [key: string]: any } = {};

  constructor(
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private metricSevice: MetricService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
  ) {
    this.catalog = [];
    this.metricConverter = new MetricConverter();
    this.catalogConfig = new CatalogConfiguration();

    this.startIndex = 0;
    this.endIndex = 3;
    this.rows = 3;
    this.filtredCatalog = [];
    this.selectedMetricsNode = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.filterDataPage();
  }
  filterDataPage() {
    this.metricSevice.getFiltredCatalog(this.filterWord).subscribe((res) => {
      this.catalog = this.metricConverter.toMetricSectionTree(res, this.data.isEditable);
      if (!this.data.isEditable) {
        this.updateSelectedMetrics();
      }
      this.isLoading = false;
    });
    console.log(this.catalog);
  }

  updateSelectedMetrics() {
    this.catalog.map((sec) => {
      let section = sec[0];
      let selectedSubSectionSize = 0;
      section.children.map((subSection) => {
        let selectedMetricsSize = 0;
        subSection.children.map((metric) => {
          if (!isUndefined(this.data.selectedMetrics.find((elt) => elt.id == metric.data.entity.id))) {
            this.selectedMetricsNode.push(metric);
            selectedMetricsSize++;
          }
        });
        if (selectedMetricsSize == subSection.children.length && subSection.children.length > 0) {
          this.selectedMetricsNode.push(subSection);
          selectedSubSectionSize++;
        } else if (selectedMetricsSize > 0) {
          subSection.partialSelected = true;
          section.partialSelected = true;
        }
      });
      if (selectedSubSectionSize == section.children.length && section.children.length > 0) {
        this.selectedMetricsNode.push(section);
        selectedSubSectionSize++;
      }
    });
  }

  addSection() {
    let windowConf = { ...ADD_SECTION_NAME_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addSection;
    this.windowService
      .openWindowDeprecated(
        AddSectionNameComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_SECTION_NAME),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.createSection(res);
          if (this.data.isEditable) this.updateFiltredCatalog();
        });
      });
  }

  editSection(section: any) {
    let windowConf = { ...EDIT_SECTION_NAME_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.editSection;
    let data: any = {};
    data.label = section.label;
    this.windowService
      .openWindowDeprecated(
        AddSectionNameComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_SECTION_NAME),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          section.data.editedLabel = res;
          section.data.entity.name = section.data.editedLabel;
          section.label = section.data.entity.name;
        });
      });
  }

  createSection(label: string) {
    let section: TreeNode[] = [];
    let node: TreeNode = {
      label,
      data: { entity: new MetricSection(), index: this.catalog.length, showEdit: false },
      children: [],
      type: 'SECTION',
      expanded: true,
    };
    node.data.entity.name = label;
    section.push(node);
    this.catalog = [section, ...this.catalog];
  }
  addNode(rowNode) {
    if (rowNode.level == 0) {
      this.addSubSection(rowNode);
    } else {
      this.addMetric(rowNode);
    }
  }

  addSubSection(rowNode: any) {
    let windowConf = { ...EDIT_SECTION_NAME_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addSubsection;
    this.windowService
      .openWindowDeprecated(
        AddSectionNameComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_SUB_SECTION_NAME),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let subSection: TreeNode = {
            label: res,
            data: { entity: new MetricSection(), index: rowNode.node.children.length, showEdit: false },
            children: [],
            type: 'SUBSECTION',
            expanded: true,
          };
          subSection.data.entity.name = res;
          this.insertNode(rowNode, subSection);
        });
      });
  }
  insertNode(rowNode, node) {
    let sectionIndex = this.getSectionIndex(rowNode);

    rowNode.node.children.push(node);
    this.catalog[sectionIndex] = [...this.catalog[sectionIndex]];
  }
  addMetric(rowNode: any) {
    let windowConf = { ...ADD_METRIC_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addMetric;
    this.windowService
      .openWindowDeprecated(
        AddMetricComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_METRIC),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let metric: TreeNode = {
            label: res.name,
            data: { entity: res, index: rowNode.node.children.length, showEdit: false },
            children: [],
            type: 'METRIC',
          };
          this.insertNode(rowNode, metric);
        });
      });
  }
  editNode(rowNode: any) {
    let windowConf = { ...ADD_METRIC_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addMetric;
    if (rowNode.level == 2) {
      this.windowService
        .openWindowDeprecated(
          AddMetricComponent,
          rowNode.node.data.entity,
          this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_METRIC),
        )
        .then((editWindow) => {
          editWindow.onDataChange.subscribe((res) => {
            rowNode.node.data.entity = res;
          });
        });
    } else {
      rowNode.node.data.editedLabel = rowNode.node.data.entity.name;
      rowNode.node.data.showEdit = true;
    }
  }

  saveNode(rowNode: any) {
    rowNode.node.data.entity.name = rowNode.node.data.editedLabel;
    rowNode.node.data.showEdit = false;
  }
  save() {
    if (this.saveLocked) return;
    this.saveLocked = true;
    let aux = [...this.catalog];
    this.catalogConfig.catalog = this.metricConverter.toMetricSection(aux);
    this.metricSevice.saveCatalog(this.catalogConfig).subscribe((res: any[]) => {
      this.attachIdAttributeToCreatedElements(res);
      console.log(this.catalog);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Catalog saved successfully',
        'Success',
      );
      this.saveLocked = false;
    });
  }

  validateSelection() {
    let metrics: Metric[] = [];
    this.selectedMetricsNode.map((element) => {
      if (element.type == 'METRIC') {
        metrics.push(element.data.entity);
      }
    });
    this.dataChangeEvent.emit(metrics);
    this.closeEvent.emit();
  }
  confirmNodeDelete(rowNode: any) {
    let sectionIndex = this.getSectionIndex(rowNode);
    rowNode.node.data.entity.active = false;
    if (rowNode.level == 0) {
      !isNil(rowNode.node.data.entity.id)
        ? this.catalogConfig.deletedMetricSections.push(rowNode.node.data.entity.id)
        : null;
      this.catalog.splice(sectionIndex, 1);
    } else {
      if (rowNode.level == 1) {
        !isNil(rowNode.node.data.entity.id)
          ? this.catalogConfig.deletedMetricSections.push(rowNode.node.data.entity.id)
          : null;
      } else {
        !isNil(rowNode.node.data.entity.id)
          ? this.catalogConfig.deletedMetrics.push(rowNode.node.data.entity.id)
          : null;
      }
      rowNode.parent.children.splice(rowNode.parent.children.indexOf(rowNode.node), 1);
      this.catalog[sectionIndex] = [...this.catalog[sectionIndex]];
    }
  }
  deleteNode(rowNode: any) {
    this.confirmationDialogService
      .displayConfirmModal('This value might be used in another Module ! Are you sure you want to delete it?')
      .subscribe(() => {
        this.confirmNodeDelete(rowNode);
      });
  }

  deleteSection(section: any) {
    this.confirmationDialogService
      .displayConfirmModal(
        'The metrics of this section might be used in another Module ! Are you sure you want to delete it?',
      )
      .subscribe(() => {
        this.confirmSectionDelete(section);
      });
  }

  confirmSectionDelete(section: any) {
    let sectionIndex = this.catalog.findIndex((arr) => arr[0] == section);
    section.data.entity.active = false;
    !isNil(section.data.entity.id) ? this.catalogConfig.deletedMetricSections.push(section.data.entity.id) : null;
    this.catalog.splice(sectionIndex, 1);
  }

  getSectionIndex(rowNode: any) {
    let index = -1;
    let node: TreeNode;
    if (rowNode.level == 0) {
      node = rowNode.node;
    } else {
      node = rowNode.level == 1 ? rowNode.parent : rowNode.parent.parent;
    }
    this.catalog.some((sec) => {
      index++;
      if (sec.indexOf(node) > -1) {
        return true;
      }
    });
    return index;
  }

  onSelect(event) {}
  updateFiltredCatalog() {
    this.startIndex =
      this.catalog.length % this.rows != 0
        ? Math.floor(this.catalog.length / this.rows) * this.rows
        : Math.floor(this.catalog.length / this.rows) * (this.rows - 1);
    this.endIndex = this.startIndex + this.rows;
    this.filtredCatalog = [];
    this.filtredCatalog = this.catalog.slice(this.startIndex, this.endIndex);
  }

  toggle(event) {
    if (!isNil(this.definitions) && this.definitions.length != 0 && this.definitions[0].definition != '')
      this.op.toggle(event);
  }
  setDefinition(entity: any) {
    this.definitions =
      isNil(entity.definitions) || (!isNil(entity.definitions) && entity.definitions.length == 0)
        ? null
        : entity.definitions;
    if (!isNil(this.definitions)) this.definitions = this.definitions.filter((def) => def.language == 'EN');
  }

  attachIdAttributeToCreatedElements(response: any[]) {
    this.catalog.map((section: any[]) => {
      const sectionDataEntity = section[0].data.entity;
      if (isNil(sectionDataEntity.id)) {
        sectionDataEntity.id = this.getSectionFromResponse(response, sectionDataEntity).id;
      }
      sectionDataEntity.subSections.map((subSection: { id: number; name: string; metrics: any[] }) => {
        if (isNil(subSection.id)) {
          subSection.id = this.getSubSectionIndex(response, sectionDataEntity, subSection).id;
        }
        subSection.metrics.map((metric: { id: number; name: string }) => {
          if (isNil(metric.id)) {
            metric.id = this.getMetricIndex(response, sectionDataEntity, subSection, metric).id;
          }
        });
      });
    });
  }

  cancel() {}

  viewHistory(metric?) {
    console.log(metric);
    console.log(metric.node.data.entity);
    const title = 'Revisions';
    const data = { entity: metric.node.data.entity, entityName: EntityAuditEnum.METRIC_NAME };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  private getSectionFromResponse(response: any[], section: { id: number; name: string; subSections: any[] }) {
    return response.find((aSection) => aSection.name == section.name);
  }

  private getSubSectionIndex(
    response: any[],
    section: { id: number; name: string; subSections: any[] },
    subSection: { id: number; name: string; metrics: any[] },
  ) {
    return response
      .find((aSection) => aSection.name == section.name)
      .subSections.find((aSubSection) => aSubSection.name == subSection.name);
  }

  private getMetricIndex(
    response: any[],
    section: { id: number; name: string; subSections: any[] },
    subSection: { id: number; name: string; metrics: any[] },
    metric: { id: number; name: string },
  ) {
    return response
      .find((aSection) => aSection.name == section.name)
      .subSections.find((aSubSection) => aSubSection.name == subSection.name)
      .metrics.find((aMetric) => aMetric.name == metric.name);
  }
}
