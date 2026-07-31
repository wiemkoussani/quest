import { Component, ElementRef, EventEmitter, HostListener, Input, OnInit, Output, ViewChild } from '@angular/core';
import { TreeNode } from 'primeng/api';
import { WindowConfigService, WindowService, INTRO_CONFIG_PIPELINE } from 'window-lib';
import { PERCENTAGE_DISTRIBUTION_CONFIG } from '../../../config/snapshot.config';
import { TreePercentageDistributionComponent } from '../tree-percentage-distribution/tree-percentage-distribution.component';
import { SectorTreePercentageDistributionComponent } from '../sector-tree-percentage-distribution/sector-tree-percentage-distribution.component';
import { isNil } from 'lodash';

@Component({
  selector: 'app-custom-tree',
  templateUrl: './custom-tree.component.html',
  styleUrls: ['./custom-tree.component.css'],
})
export class CustomTreeComponent implements OnInit {
  private _treeData: any[];
  @Input()
  set treeData(value: any[]) {
    this._treeData = value;

    if (value) {
      this.buildTreePaths(value);
    }
  }

  get treeData(): any[] {
    return this._treeData;
  }
  @Input() originalTreeData: any[] = [];
  @Input() withInput: boolean = false;
  @Input() placeholder: string;
  @Input() type: string;
  @Input() searchArray: any[];
  @Input() validTotalPercentage: boolean = true;
  @Input() icon: string = 'fas fa-dice-d6';
  @Input() withPercentage: boolean;

  @Output() _updateSelectedElements = new EventEmitter<any>();
  @Output() selectedElementsEmpty: EventEmitter<boolean> = new EventEmitter<boolean>();

  show: boolean;
  filter: string = '';
  private _selectedElements: any[] = [];
  get selectedElements(): any[] {
    return this._selectedElements;
  }
  set selectedElements(value: any[]) {
    this._selectedElements = value ?? [];
    this._selectedElements.forEach((element: any) => {
      if (isNil(element.children) || element.children.length === 0) {
        this.changePartialSelectionForParents(element);
      }
    });
    this.elementsToBeDisplayed = this.buildElementsToBeDisplayed();
  }
  elementsToBeDisplayed: any[] = [];
  temporarySelectedElements: any[] = [];
  updateConfig: any = {};
  touched: boolean = false;
  header: string = '';
  percentageDialogVisible: boolean = false;
  isEqualDistribution: boolean = false;
  clones: any[] = [];

  distributionComponent: TreePercentageDistributionComponent;

  sectorTreePercentageDistributionComponent: SectorTreePercentageDistributionComponent =
    new SectorTreePercentageDistributionComponent();

  @ViewChild('panel') panel: any;

  constructor(
    private windowService?: WindowService,
    private windowConfigService?: WindowConfigService,
    private el?: ElementRef,
  ) {}

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: Event) {
    if (this.show && this.panel && this.panel.overlayVisible) {
      const overlayEl = this.panel.el?.nativeElement || this.panel.containerViewChild?.nativeElement;

      const clickedInside =
        this.el.nativeElement.contains(event.target) || (overlayEl && overlayEl.contains(event.target));

      if (!clickedInside) {
        this.panel.hide();
        this.show = false;
      }
    }
  }

  ngOnInit() {
    if (this.type == 'category') {
      this.assignMockIdsToParents(this.treeData);
    }

    this.header = this.type == 'region' ? 'Countries percentage distribution' : 'Sectors percentage distribution';
    console.log(this.selectedElements);
    console.log(this.elementsToBeDisplayed);
  }

  assignMockIdsToParents(tree: any[], startId: number = -1000) {
    let currentId = startId;
    tree.forEach((node) => {
      // If node has children and has a duplicate/invalid ID, assign a unique mock ID
      if (node.children && node.children.length > 0 && node.id === -1) {
        node.id = currentId;
        node.mockId = true;
        currentId--;
      }
      if (node.children) {
        currentId = this.assignMockIdsToParents(node.children, currentId);
      }
    });
    return currentId;
  }

  displayPercentageDistribution() {
    this.cloneElements();
    var percentageChange: EventEmitter<any> = new EventEmitter<any>();
    let data: any = {
      elements: [...this.clones],
      treeData: [...this.treeData],
      type: this.type,
      event: percentageChange,
    };
    var exitAfterSave: boolean = false;
    percentageChange.subscribe((value) => {
      this._updateSelectedElements.emit(value);
    });
    let windowConf = { ...PERCENTAGE_DISTRIBUTION_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.sectorDistribution;
    if (this.type == 'region') {
      this.windowService
        .openWindow(
          SectorTreePercentageDistributionComponent,
          data,
          this.windowConfigService.createConfig(windowConf, 'Countries percentage distribution'),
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
        .openWindow(
          SectorTreePercentageDistributionComponent,
          data,
          this.windowConfigService.createConfig(windowConf, 'Sectors percentage distribution'),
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

            console.log(this.elementsToBeDisplayed);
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
    if (event && event.originalEvent) {
      event.originalEvent.stopPropagation();
      event.originalEvent.preventDefault();
    } else if (event && event.stopPropagation) {
      event.stopPropagation();
    }

    let isChecked;
    if (typeof event === 'boolean') {
      isChecked = event;
    } else if (event.checked !== undefined) {
      isChecked = event.checked;
    } else {
      isChecked = true;
    }

    if (isChecked) {
      if (!this.temporarySelectedElements?.find((el) => el.id === node.id && el.label === node.label)) {
        this.selectNodeAndChildren(node, true, false);

        this.temporarySelectedElements = [...this.selectedElements];
      }
    } else {
      // Deselect node and all children - this handles unchecking parent from tree
      if (operationOrigin.toLowerCase() === 'tree') {
        this.selectNodeAndChildren(node, false, false);
        // Emit remove for the node and all its children
        this.updateConfig.node = node;
        this.updateConfig.operation = 'remove';
        this._updateSelectedElements.emit(this.updateConfig);
      } else {
        // Single node removal
        const index = this.selectedElements.findIndex((el) => el.id === node.id);
        if (index !== -1) {
          this.selectedElements.splice(index, 1);
        }
        this.unselectNode(node.id, this.treeData);

        this.updateConfig.node = node;
        this.updateConfig.operation = 'remove';
        this._updateSelectedElements.emit(this.updateConfig);
      }

      const tempIndex = this.temporarySelectedElements.findIndex((el) => el.id === node.id);
      if (tempIndex !== -1) {
        this.temporarySelectedElements.splice(tempIndex, 1);
      }

      node.data = '';
    }

    this.selectedElements = [...this.selectedElements];
    this.equalizePourcent();
  }

  buildElementsToBeDisplayed(): any[] {
    const result: any[] = [];
    this.selectedElements.forEach((node) => {
      if (!isNil(node.parent) && !this.areAllSiblingsSelected(node)) {
        if (!result.find((el) => el.id === node.parent.id)) {
          node.parent.displayLabel = node.parent.path;
          node.parent.displayLabel += ' : ';
          node.parent.children.forEach((child) => {
            if (child.selectable) {
              child.displayLabel = `${child.label} ${child.data}%`;
            }
          });
          result.push(node.parent);
        }
      }
      if (isNil(node.parent)) {
        if (!result.find((el) => el.id === node.id)) {
          result.push(node);
        }
      }
    });

    return result;
  }

  areAllSiblingsSelected(node: any): boolean {
    if (!node?.parent || !node?.parent?.children) {
      return false;
    }

    return node.parent.children.every((child) => child.selectable === true);
  }

  selectNodeAndChildren(node: any, isSelected: boolean, skipParentInChips: boolean = false) {
    node.selectable = isSelected;
    this.changePartialSelectionForParents(node);
    const isParentNode = node.children && node.children.length > 0;

    // Add or remove from selectedElements
    if (isSelected) {
      if (this.areAllSiblingsSelected(node) && !node.parent.selectable) {
        this.selectNodeAndChildren(node.parent, isSelected, skipParentInChips);
      }
      if (!skipParentInChips || !isParentNode) {
        // Check if not already in selectedElements (use both id and label for uniqueness)
        if (!this.selectedElements.find((el) => el.id === node.id && el.label === node.label)) {
          node.displayLabel = node.label;
          this.selectedElements.push({ ...node });
          this.updateConfig.node = node;
          this.updateConfig.operation = 'add';
          this._updateSelectedElements.emit(this.updateConfig);
        }
      }
    } else {
      if (node.parent?.selectable) {
        this.deselectNodeParents(node);
      }
      // // Then remove the node itself
      this.selectedElements = this.selectedElements.filter((el) => el.id !== node.id);
      this.temporarySelectedElements = this.temporarySelectedElements.filter((el) => el.id !== node.id);

      this.updateConfig.node = node;
      this.updateConfig.operation = 'remove';
      this._updateSelectedElements.emit(this.updateConfig);

      if (this.withInput) node.data = '';
    }
    console.log(this.treeData);
    // Recursively handle children
    if (node.children && node.children.length > 0) {
      node.children.forEach((child) => {
        if (!isSelected) {
          if (child.selectable === true) {
            this.selectNodeAndChildren(child, isSelected, false);
          }
        } else {
          this.selectNodeAndChildren(child, isSelected, false);
        }
      });
    }
  }

  deselectNodeParents(node: any) {
    if (node?.parent?.selectable) {
      node.parent.selectable = false;
      const index = this.selectedElements.findIndex((el) => el.id === node.parent.id && el.label === node.parent.label);
      if (index !== -1) {
        this.selectedElements.splice(index, 1);
      }
      const tempIndex = this.temporarySelectedElements.findIndex((el) => el.id === node.parent.id);
      if (tempIndex !== -1) {
        this.temporarySelectedElements.splice(tempIndex, 1);
      }
      this.updateConfig.node = node.parent;
      this.updateConfig.operation = 'remove';
      this._updateSelectedElements.emit(this.updateConfig);

      if (this.withInput) node.parent.data = '';
      this.deselectNodeParents(node.parent);
    }
  }
  changePartialSelectionForParents(node: any) {
    if (node?.parent?.children) {
      let selectedExist = false;
      let nonSelectedExist = false;
      let partiallySelectedExist = false;
      node?.parent?.children.forEach((child) => {
        if (child.selectable === true) {
          selectedExist = true;
        } else {
          nonSelectedExist = true;
        }
        if (child.partialSelected) {
          partiallySelectedExist = true;
        }
      });
      if ((selectedExist && nonSelectedExist) || partiallySelectedExist) {
        node.parent.partialSelected = true;
      } else {
        node.parent.partialSelected = false;
      }
      this.changePartialSelectionForParents(node.parent);
    }
  }

  findParentNodeByChild(childId: number, childLabel: string, tree: any[], parent: any = null): any {
    for (let node of tree) {
      // Check if this node has the child we're looking for
      if (node.children && node.children.length > 0) {
        const childFound = node.children.find((child) => child.id === childId && child.label === childLabel);

        if (childFound) {
          return node;
        }

        // Recursively search deeper in the tree
        const foundParent = this.findParentNodeByChild(childId, childLabel, node.children, node);
        if (foundParent) {
          return foundParent;
        }
      }
    }
    return null;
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
  buildTreePaths(tree: any[]) {
    tree.forEach((node) => {
      this.buildNodesPath(node);
    });
  }
  buildNodesPath(node: any) {
    if (isNil(node.parent)) {
      (node as any).path = node.label;
    } else {
      (node as any).path = `${(node.parent as any).path} > ${node.label}`;
    }

    if (!isNil(node.children)) {
      node.children.forEach((child) => {
        child.parent = node;
        this.buildNodesPath(child);
      });
    }
    if (isNil(node.children) || node.children.length === 0) {
      this.changePartialSelectionForParents(node);
    }
  }

  extractRealNodeListFromTree(nodeId: number, tree: any[], realNodeList: any) {
    tree.map((node) => {
      if (node.id == nodeId) {
        realNodeList.push(node);
      } else if (node.children != undefined) {
        this.extractRealNodeListFromTree(nodeId, node.children, realNodeList);
      }
    });
  }

  removeChip(event) {
    const nodeToRemove = event.value;

    // Find the actual node in the tree using both id and label
    const realNodeList: any[] = [];
    this.extractRealNodeListFromTree(nodeToRemove.id, this.treeData, realNodeList);

    // If multiple nodes with same ID exist, filter by label
    let actualNode = realNodeList.find((n) => n.label === nodeToRemove.label) || realNodeList[0];

    if (actualNode) {
      this.selectNodeAndChildren(actualNode, false, false);
    }

    this.clones = this.clones.filter((el) =>
      this.selectedElements.find((selected) => selected.id === el.id && selected.label === el.label),
    );

    this.temporarySelectedElements = this.temporarySelectedElements.filter((el) =>
      this.selectedElements.find((selected) => selected.id === el.id && selected.label === el.label),
    );
    //this.selectNodeAndChildren(nodeToRemove, false, false);
    this.equalizePourcent();
  }

  unselectNode(nodeId: number, tree: any[]) {
    tree.map((node) => {
      if (node.id == nodeId) {
        node.selectable = false;
        if (this.withInput) node.data = '';
        this.changePartialSelectionForParents(node);
      } else if (node.children != undefined) {
        this.unselectNode(nodeId, node.children);
      }
    });
  }

  deselectParentNodes(nodeId: number, tree: any[], parentNode: any = null): boolean {
    for (let node of tree) {
      if (node.id === nodeId) {
        // Found the node, now deselect the parent chain
        if (parentNode) {
          this.deselectNodeOnly(parentNode);
        }
        return true;
      }

      if (node.children && node.children.length > 0) {
        // Recursively search in children, passing current node as parent
        if (this.deselectParentNodes(nodeId, node.children, node)) {
          this.deselectNodeOnly(node);
          return true;
        }
      }
    }
    return false;
  }

  deselectNodeOnly(node: any) {
    node.selectable = false;

    const index = this.selectedElements.findIndex((el) => el.id === node.id);
    if (index !== -1) {
      this.selectedElements.splice(index, 1);
    }

    const tempIndex = this.temporarySelectedElements.findIndex((el) => el.id === node.id);
    if (tempIndex !== -1) {
      this.temporarySelectedElements.splice(tempIndex, 1);
    }

    if (this.withInput) {
      node.data = '';
    }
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
  checkSelection(node: any) {
    if (node.selectable) return true;
    let result: boolean = false;
    if (!isNil(node?.children) && node.children.length > 0) {
      node.children.forEach((child) => {
        if (child.selectable) result = true;
      });
    }
    return result;
  }

  equalizePourcent() {
    this.cloneElements();
    var percentageChange: EventEmitter<any> = new EventEmitter<any>();
    let data: any = {
      elements: [...this.clones],
      treeData: [...this.treeData],
      type: this.type,
      event: percentageChange,
    };
    this.sectorTreePercentageDistributionComponent.data = data;
    percentageChange.subscribe((value) => {
      this._updateSelectedElements.emit(value);
    });
    this.sectorTreePercentageDistributionComponent.ngOnInit();
    this.sectorTreePercentageDistributionComponent.equalizePercentage(true);

    console.log(this.selectedElements);
    console.log(this.elementsToBeDisplayed);
  }
}
