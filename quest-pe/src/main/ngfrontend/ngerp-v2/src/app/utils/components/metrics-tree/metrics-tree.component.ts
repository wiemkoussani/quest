import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import {
  TreePercentageDistributionComponent,
  PERCENTAGE_DISTRIBUTION_CONFIG,
  SectorTreePercentageDistributionComponent,
} from 'utils-lib';
import { WindowService, WindowConfigService } from 'window-lib';
import { isUndefined } from 'lodash';
import { TreeNode } from 'primeng/api';

@Component({
  selector: 'app-metrics-tree',
  templateUrl: './metrics-tree.component.html',
  styleUrls: ['./metrics-tree.component.css'],
})
export class MetricsTreeComponent implements OnInit {
  @Input() treeData: any[];
  @Input() originalTreeData: any[] = [];
  @Input() withInput: boolean = false;
  @Input() placeholder: string;
  @Input() type: string;
  @Input() searchArray: any[] = [];
  @Input() validTotalPercentage: boolean = true;
  @Input() icon: string = 'fas fa-dice-d6';

  @Output() _updateSelectedElements = new EventEmitter<any>();
  @Output() selectedElementsEmpty: EventEmitter<boolean> = new EventEmitter<boolean>();

  show: boolean;
  filter: string = '';
  selectedElements: any[] = [];
  updateConfig: any = {};
  touched: boolean = false;
  header: string = '';
  percentageDialogVisible: boolean = false;
  isEqualDistribution: boolean = false;
  clones: any[] = [];

  distributionComponent: TreePercentageDistributionComponent;
  selection: any[] = [];

  constructor(private windowService?: WindowService, private windowConfigService?: WindowConfigService) {}

  ngOnInit() {
    this.header = this.type == 'region' ? 'Countries percentage distribution' : 'Sectors percentage distribution';
  }

  cancelAllSelection() {
    this.selection = [];
  }

  displayPercentageDistribution() {
    this.cloneElements();
    var percentageChange: EventEmitter<any> = new EventEmitter<any>();
    let data: any = {
      elements: [...this.clones],
      treeData: [...this.originalTreeData],
      type: this.type,
      event: percentageChange,
    };
    var exitAfterSave: boolean = false;
    percentageChange.subscribe((value) => {
      this._updateSelectedElements.emit(value);
    });
    if (this.type == 'region') {
      this.windowService
        .openWindowDeprecated(
          TreePercentageDistributionComponent,
          data,
          this.windowConfigService.createConfig(PERCENTAGE_DISTRIBUTION_CONFIG, 'Countries percentage distribution'),
        )
        .then((window) => {
          window.onClose.subscribe(() => {
            if (!exitAfterSave) {
              this.selectedElements = [...this.clones];
              percentageChange.unsubscribe();
              this.reCheckValidation();
            }
          });
          window.onDataChange.subscribe(() => {
            exitAfterSave = true;
          });
        });
    } else {
      this.windowService
        .openWindowDeprecated(
          SectorTreePercentageDistributionComponent,
          data,
          this.windowConfigService.createConfig(PERCENTAGE_DISTRIBUTION_CONFIG, 'Sectors percentage distribution'),
        )
        .then((window) => {
          window.onClose.subscribe(() => {
            if (!exitAfterSave) {
              this.selectedElements = [...this.clones];
              percentageChange.unsubscribe();
              this.reCheckValidation();
            }
          });
          window.onDataChange.subscribe(() => {
            exitAfterSave = true;
          });
        });
    }
  }

  reCheckValidation() {
    this.selectedElements.forEach((value) => {
      let conf: any = { node: value, operation: 'update' };
      this._updateSelectedElements.emit(conf);
    });
  }

  cloneElements() {
    this.clones = [];
    this.selectedElements.forEach((elt) => {
      let duplicateElt: any = { ...elt };
      this.clones.push(duplicateElt);
    });
  }

  updateSelectedElements(event, node, operationOrigin?: string) {
    if (event) {
      this.updateConfig.node = node;
      this.updateConfig.operation = 'add';
      this._updateSelectedElements.emit(this.updateConfig);
      if (operationOrigin.toLowerCase() == 'auto complete') {
        this.selectNode(node.id, this.treeData);
      } else {
        node.displayLabel = node.label;
        this.selectedElements.push({ ...node });
      }
    } else {
      this.updateConfig.node = node;
      this.updateConfig.operation = 'remove';
      this._updateSelectedElements.emit(this.updateConfig);
      let index: number = this.selectedElements.findIndex((element) => element.id == node.id);
      if (index !== -1) {
        this.selectedElements.splice(index, 1);
        node.data = '';
      }
    }
  }

  selectNode(nodeId: number, tree: any[]) {
    tree.map((node) => {
      if (node.id == nodeId) {
        node.selectable = true;
      } else if (node.children != undefined) {
        this.selectNode(nodeId, node.children);
      }
    });
  }


  removeChip($event) {
    if ($event.type == 'template') {
      this.selection = this.selection.filter((value) => {
        return value.type == 'template' && value.id != $event.id;
        // (value.type == "group" && !isUndefined($event.parent) && value.parent.id != $event.id) ||
        // (value.type == "metric" && !isUndefined($event.parent) && !isUndefined($event.parent.parent) && value.id != $event.parent.parent.id)
      });
      const templateToUnselect = this.treeData.find((template) => template.id == $event.id);
      if (templateToUnselect.partialSelected) {
        templateToUnselect.partialSelected = false;
        templateToUnselect.children.map((group) => {
          if (group.partialSelected) {
            group.partialSelected = false;
          }
        });
      }
    }
    this.onNodeUnselectHandler({ node: $event });
  }

  unselectNode(nodeId: number, tree: any[]) {
    tree.map((node) => {
      if (node.id == nodeId) {
        node.selectable = false;
        if (this.withInput) node.data = '';
      } else if (node.children != undefined) {
        this.unselectNode(nodeId, node.children);
      }
    });
  }

  search() {
    if (this.filter.length != 0) {
      this.treeData.map((node) => {
        let aux: boolean = false;
        aux = this.searchChildren(node);
        if (!aux) {
          node.styleClass = 'hide';
        } else {
          node.styleClass = '';
          node.expanded = true;
        }
      });
    } else {
      this.initTree(this.treeData);
    }
  }

  searchChildren(node: TreeNode): boolean {
    let aux: boolean = false;
    if (!aux && node.label.toLowerCase().includes(this.filter.toLowerCase())) {
      node.styleClass = '';
      node.expanded = false;
      aux = true;
    } else {
      if (node.children == undefined) {
        if (!node.label.toLowerCase().includes(this.filter.toLowerCase())) {
          node.styleClass = 'hide';
        } else {
          node.styleClass = '';
          aux = true;
        }
      } else {
        let bool: boolean = false;
        node.children.map((child) => {
          aux = this.searchChildren(child);
          if (aux) {
            bool = true;
          }
        });
        if (!bool) {
          node.styleClass = 'hide';
        } else {
          node.styleClass = '';
          node.expanded = true;
          aux = true;
        }
      }
    }
    return aux;
  }

  initTree(tree: TreeNode[]) {
    tree.map((node) => {
      node.styleClass = '';
      if (node.children != undefined) {
        node.expanded = false;
        this.initTree(node.children);
      }
    });
  }

  onNodeSelectHandler($event: any) {
    // this.selection.push(selectAllLevels(this.treeData[1]));
    const selectedMetricsExplicit = this.extractSelectedMetrics();
    const unselectedMetrics = this.extractUnselectedMetrics(selectedMetricsExplicit, this.treeData);
    const selectedGroupExplicit = this.extractSelectedGroup();
    const unselectedGroups = this.extractUnselectedGroups(selectedGroupExplicit, this.treeData);
    this.selectedElements = this.extractSelectedTemplates();
    this._updateSelectedElements.emit({
      selectedTemplates: this.selectedElements,
      unselectedMetrics,
      unselectedGroups,
    });
  }

  onNodeUnselectHandler($event: any) {
    this.onNodeSelectHandler($event);
  }

  private extractSelectedTemplates() {
    const templates = this.selection.filter((value) => value.type == 'template');
    const groups = this.selection.filter((value) => value.type == 'group').map((value) => value.parent);
    const metrics = this.selection
      .filter((value) => value.type == 'metric')
      .map((value) => {
        if (!isUndefined(value.parent)) {
          return value.parent.parent;
        }
      });
    let list = [...templates, ...groups, ...metrics];
    list = list.filter((value) => !isUndefined(value));
    const selectedElements = [];
    for (let i = 0; i < list.length; i++) {
      if (!selectedElements.some((value) => value.id == list[i].id)) {
        selectedElements.push(list[i]);
      }
    }
    return selectedElements;
  }

  private extractSelectedMetrics() {
    const result = this.selection
      .filter((value) => value.type == 'metric')
      .map((value) => {
        if (!isUndefined(value.parent)) {
          return { templateId: value.parent.parent.id, groupLabel: value.parent.label, key: value.key };
        }
      });
    return result.filter((value) => !isUndefined(value));
  }

  private extractSelectedGroup() {
    let result = this.selection
      .filter((value) => value.type == 'group')
      .map((value) => {
        if (!isUndefined(value.parent)) {
          return { templateId: value.parent.id, groupLabel: value.label };
        }
      });
    result = result.filter((value) => !isUndefined(value));
    let groupFromSelectedMetrics = this.selection
      .filter((value) => value.type == 'metric')
      .map((metric) => {
        if (!isUndefined(metric.parent)) {
          return { templateId: metric.parent.parent.id, groupLabel: metric.parent.label };
        }
      });
    groupFromSelectedMetrics = groupFromSelectedMetrics.filter((value) => !isUndefined(value));
    groupFromSelectedMetrics.map((value) => {
      if (!result.some((group) => group.templateId == value.templateId && group.groupLabel == value.groupLabel))
        result.push(value);
    });
    return result;
  }

  private extractUnselectedMetrics(
    selectedMetricsExplicit: { groupLabel: any; templateId: any; key: any }[],
    treeData: any[],
  ) {
    const result = [];
    treeData.forEach((template) => {
      const _selectedMetricTemplate = selectedMetricsExplicit.filter((metric) => metric.templateId == template.id);
      if (!isUndefined(template.children) && _selectedMetricTemplate.length > 0) {
        template.children.forEach((group) => {
          const _selectedMetricTemplateGroup = _selectedMetricTemplate.filter(
            (metric) => metric.groupLabel == group.label,
          );
          if (!isUndefined(group.children) && _selectedMetricTemplateGroup.length > 0) {
            const unselected = group.children.filter(
              (treeDataMetric) => !_selectedMetricTemplateGroup.some((metric) => metric.key == treeDataMetric.key),
            );
            unselected.forEach((unselected) => {
              result.push({
                key: unselected.key,
                label: unselected.label,
                groupLabel: unselected.parent.label,
                templateId: unselected.parent.parent.id,
              });
            });
          }
        });
      }
    });
    return result;
  }

  private extractUnselectedGroups(selectedGroupExplicit: { groupLabel: any; templateId: any }[], treeData: any[]) {
    const result = [];
    treeData.forEach((template) => {
      const _selectedGroupTemplate = selectedGroupExplicit.filter((group) => group.templateId == template.id);
      if (!isUndefined(template.children) && _selectedGroupTemplate.length > 0) {
        const unselected = template.children.filter(
          (treeDataGroup) => !_selectedGroupTemplate.some((group) => group.groupLabel == treeDataGroup.label),
        );
        unselected.forEach((unselected) => {
          result.push({ groupLabel: unselected.label, templateId: unselected.parent.id });
        });
      }
    });
    return result;
  }
}
