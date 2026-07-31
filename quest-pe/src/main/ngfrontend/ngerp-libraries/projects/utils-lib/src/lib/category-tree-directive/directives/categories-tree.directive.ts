import {
  AfterContentInit,
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Inject,
  Input,
  NgModule,
  OnChanges,
  Output,
  SimpleChanges,
  ViewContainerRef,
} from '@angular/core';
import { Subject } from 'rxjs';
import { CustomTreeComponent } from '../../countries-tree-directive/Components/custom-tree/custom-tree.component';
import { ParameterStorageServiceInterface } from '../../countries-tree-directive/Interfaces/parameter-storage.service.interface';
import { TreeConverter } from '../../countries-tree-directive/services/tree-converter';
import { isNil } from 'lodash';

@Directive({
  selector: '[categories-tree]',
  exportAs: 'CategoriesTree',
})
export class CategoriesTreeDirective implements AfterContentInit, OnChanges {
  @Input() selectedElements: any[];
  @Input() onlyLowestLevel: boolean = false;
  @Input() withPercentage: boolean = false;
  @Input() editMode: boolean = false;
  @Input() singleSelection: boolean = false;
  @Input() isFromContactFilter: boolean = false;
  @Input() contactCategories: any[];
  @Output() tree: EventEmitter<CustomTreeComponent> = new EventEmitter();
  @Output() selectedElementsChange: EventEmitter<any> = new EventEmitter();
  @Output() isValid: EventEmitter<boolean> = new EventEmitter();
  treeConverter = new TreeConverter();

  treeComponent: CustomTreeComponent = new CustomTreeComponent();
  treeData: any[] = [];
  maxCallStack: boolean = true;
  validTotalPercentage: boolean = true;
  init: boolean = true;
  subject = new Subject<any[]>();
  _selectedElements: any[] = [];

  constructor(
    private container: ViewContainerRef,
    private cfr: ComponentFactoryResolver,
    @Inject('ParameterStorageService') private parameterStorageService: ParameterStorageServiceInterface,
  ) {
    const treeFactory = this.cfr.resolveComponentFactory(CustomTreeComponent);
    const treeComponentRef = this.container.createComponent(treeFactory);
    this.treeComponent = treeComponentRef.instance;
    this.treeComponent.type = 'category';
    this.treeData = this.treeConverter.toTreeCategory(this.parameterStorageService.edmCategories);
    this.treeComponent.treeData = this.treeData;
    this.treeComponent._updateSelectedElements.subscribe((updateConfig) => {
      if (updateConfig.operation == 'add') this.addElement(updateConfig.node);
      else if (updateConfig.operation == 'remove') this.removeElement(updateConfig.node);
      else if (updateConfig.operation == 'update') this.updateElement(updateConfig.node);

      this.selectedElementsChange.emit(this._selectedElements);
      this.validateTotalPercentage();
    });
  }

  ngOnChanges(changes: SimpleChanges) {
    if (this.init) {
      let data = this.isFromContactFilter ? this.contactCategories : this.parameterStorageService.edmCategories;
      this.treeData = this.isFromContactFilter ? data : this.treeConverter.toTreeCategory(data);
      this._selectedElements = changes.selectedElements?.currentValue ? changes.selectedElements?.currentValue : [];
      this.treeComponent.treeData = this.treeData;
      this.treeComponent.searchArray = this.treeData;
      this.treeComponent.selectedElements.map((element) => {
        this.treeComponent.unselectNode(element.id, this.treeData);
      });
      this.init = false;
    }
    if (changes.selectedElements?.currentValue) {
      // this.treeComponent.selectedElements = [];
      // this._selectedElements = [];
      if (this.singleSelection == true) {
        if (changes.selectedElements.currentValue.length > 0)
          this.selectTreeNode(changes.selectedElements.currentValue[0], this.treeData);
        else this.resetTree();
      } else {
        if (
          changes.selectedElements.currentValue &&
          changes.selectedElements.currentValue.length != 0 &&
          this.editMode
        ) {
          changes.selectedElements.currentValue.map((element) => {
            let index = -1;
            if (this.withPercentage) {
              index = this._selectedElements.findIndex((location) => location.locationDto.id == element.id);
            } else {
              index = this._selectedElements.findIndex((location) => location.id == element.id);
            }
            if (index == -1) {
              this._selectedElements.push(element);
            }

            this.selectTreeNode(element, this.treeData);
          });
        }
      }
      // this.treeComponent.treeData = [...this.treeComponent.treeData];
    }
    if (changes.contactCategories?.currentValue) {
      let data = this.isFromContactFilter ? this.contactCategories : this.parameterStorageService.edmCategories;
      this.treeData = this.isFromContactFilter ? data : this.treeConverter.toTreeCategory(data);
      this.treeComponent.treeData = this.treeData;
      this.treeComponent.searchArray = this.treeData;
    }
  }

  ngAfterContentInit(): void {
    this.treeComponent.withInput = this.withPercentage;
    this.tree.emit(this.treeComponent);
    this.validateTotalPercentage();
  }

  selectTreeNode(location: any, tree: any[]) {
    let id = this.withPercentage ? location.locationDto.id : location.id;
    tree.map((node) => {
      if (node.id == id) {
        node.selectable = true;
        if (this.withPercentage) {
          node.data = location.percent;
          node.displayLabel = `${node.label} ${location.percent}%`;
          this.treeComponent.selectedElements.push(node);
        } else {
          node.displayLabel = node.label;
          if (!this.treeComponent.selectedElements.some((element) => element.id === node.id)) {
            this.treeComponent.selectedElements.push(node);
          } else {
            console.log('Element with id', node.id, 'already exists in the selected elements.');
          }
        }
      } else {
        if (node.children != undefined) {
          this.selectTreeNode(location, node.children);
        }
      }
    });
  }

  addElement(node: any) {
    if (this.withPercentage) {
      let location: any = { locationDto: {} };
      location.locationDto.id = node.id;
      location.locationDto.name = node.label;
      location.percent = 0;

      this._selectedElements.push(location);
    } else {
      let location: any = {};
      location.id = node.id;
      location.name = node.label;
      if (this.isFromContactFilter) {
        location.value = node.value;
        // location.parent = node.parent ? node.parent : null;
        // location.children = node.children ? node.children : null;
      }
      this._selectedElements.push(location);
    }
  }

  removeElement(node: any) {
    if (this.withPercentage) {
      let index = this._selectedElements.findIndex((location) => location.locationDto.id == node.id);
      if (index > -1) {
        this._selectedElements.splice(index, 1);
      }
    } else {
      let index = this._selectedElements.findIndex((location) => location.id == node.id);
      if (index > -1) {
        this._selectedElements.splice(index, 1);
      }
    }
  }

  updateElement(node: any) {
    if (this.withPercentage) {
      this._selectedElements
        .filter((location) => location.locationDto.id == node.id)
        .map((location) => {
          location.percent = Number(node.data);
        });
    }
  }

  validateTotalPercentage() {
    if (this.withPercentage) {
      let totalPercentage: number = 0;
      if (this._selectedElements.length !== 0) {
        this._selectedElements.map((location) => {
          totalPercentage += location.percent;
        });
        this.validTotalPercentage = totalPercentage == 100;
      } else {
        this.validTotalPercentage = true;
      }
      this.isValid.emit(this.validTotalPercentage);
    }
  }
  resetContactSelectedCatgoriesTree() {
    this._selectedElements = [];
    this.treeComponent.selectedElements = [];
    this.treeComponent.temporarySelectedElements = [];
    this.treeComponent.treeData.forEach((node) => (node.selectable = false));
    this.treeComponent.treeData.forEach((node) => {
      if (node?.partialSelected) node.partialSelected = false;
      if (node.children) {
        node.children.forEach((child) => {
          child.selectable = false;
        });
      }
    });

    this.selectedElementsChange.emit(this._selectedElements);
  }
  resetTree() {
    this.treeComponent.selectedElements.map((element) => {
      this.treeComponent.selectNodeAndChildren(element, false, false);
    });
    this.treeComponent.treeData.forEach((node) => {
      if (node?.partialSelected) node.partialSelected = false;
    });
    this.treeComponent.selectedElements = [];
  }

  /**
   * TODO: to be implemented after fixing categories issues
   * @param nodeIdList
   */
  selectNodeOfSavedSearch(nodeIdList: number[]) {
    let updatedNode = [];
    this.resetTree();
    console.log(nodeIdList);
    nodeIdList.forEach((nodeId) => {
      this.treeComponent.selectNode(nodeId, this.treeComponent.treeData);
    });
    this.treeComponent;
    nodeIdList.forEach((id) => {
      this.treeComponent.extractRealNodeListFromTree(id, this.treeComponent.treeData, updatedNode);
    });
    let updatedNodeForView = updatedNode.map((item) => ({ ...item, displayLabel: item.label }));
    updatedNodeForView.forEach((item) => {
      if (!isNil(item?.parent)) {
        item.parent.children.forEach((child) => {
          child.displayLabel = child.label;
        });
      }
    });
    this.treeComponent.selectedElements = updatedNodeForView;
    console.log(this.treeComponent.elementsToBeDisplayed);
    this.treeComponent.buildTreePaths(this.treeComponent.treeData);
  }
}
