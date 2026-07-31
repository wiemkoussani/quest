import {
  AfterContentInit,
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Inject,
  Input,
  NgModule,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
  ViewContainerRef,
} from '@angular/core';
import { Subject } from 'rxjs';
import { TreeConverter } from '../services/tree-converter';
import { isNil } from 'lodash';
import { DealServiceInterface } from '../Interfaces/deal.service.interface';
import { PortfolioServiceInterface } from '../Interfaces/portfolio.service.interface';
import { ParameterStorageServiceInterface } from '../Interfaces/parameter-storage.service.interface';
import { CustomTreeComponent } from '../Components/custom-tree/custom-tree.component';

@Directive({
  selector: '[countries-tree]',
  exportAs: 'CountriesTree',
})
export class CountriesTreeDirective implements OnInit, AfterContentInit, OnChanges {
  @Input() onlyLowestLevel: boolean = false;
  @Input() withPercentage: boolean = false;
  @Input() editMode: boolean = false;

  @Output() tree: EventEmitter<CustomTreeComponent> = new EventEmitter();
  @Output() selectedElementsChange: EventEmitter<any> = new EventEmitter();
  @Output() isValid: EventEmitter<boolean> = new EventEmitter();

  treeConverter = new TreeConverter();
  treeComponent: CustomTreeComponent = new CustomTreeComponent();
  treeData: any[] = [];
  countries: any[] = [];
  maxCallStack: boolean = true;
  validTotalPercentage: boolean = true;
  init: boolean = true;
  subject = new Subject<any[]>();
  _selectedElements: any[] = [];

  @Input() selectedElements: any[];

  constructor(
    private container: ViewContainerRef,
    private cfr: ComponentFactoryResolver,
    @Inject('DealService') private dealService: DealServiceInterface,
    @Inject('PortfolioService') private portfolioService: PortfolioServiceInterface,
    @Inject('ParameterStorageService') private parameterStorageService: ParameterStorageServiceInterface,
  ) {
    const treeFactory = this.cfr.resolveComponentFactory(CustomTreeComponent);
    const treeComponentRef = this.container.createComponent(treeFactory);
    this.treeComponent = treeComponentRef.instance;
    this.treeComponent.type = 'region';

    this.treeComponent._updateSelectedElements.subscribe((updateConfig) => {
      if (updateConfig.operation == 'add') this.addElement(updateConfig.node);
      else if (updateConfig.operation == 'remove') this.removeElement(updateConfig.node);
      else if (updateConfig.operation == 'update') this.updateElement(updateConfig.node);
      this.selectedElementsChange.emit(this._selectedElements);
      this.validateTotalPercentage();
    });
  }

  ngOnInit(): void {
    // this.dealService.filter.asObservable().subscribe((res) => {
    //   if (!isNil(res.locations) && res.locations.length == 0) this._selectedElements = [];
    // });
    // this.portfolioService.filter.asObservable().subscribe((res) => {
    //   if (!isNil(res.countries) && res.countries.length == 0) this._selectedElements = [];
    // });
  }

  ngOnChanges(changes: SimpleChanges) {
    if (this.init) {
      let res: any = {
        ...this.treeConverter.toTreeCountry(
          this.parameterStorageService.dealFilterParameters.countries,
          this.onlyLowestLevel,
        ),
      };
      this.treeData = res.treeData;
      this.countries = res.countries;
      this.init = false;
    }
    if (isNil(this.treeComponent.treeData) || this.treeComponent.treeData.length == 0)
      this.treeComponent.treeData = this.treeData;
    this.treeComponent.searchArray = this.countries;
    if (
      !isNil(changes.selectedElements?.currentValue) &&
      changes.selectedElements?.currentValue.length !== 0 &&
      this.editMode &&
      this.maxCallStack
    ) {
      changes.selectedElements.currentValue.map((location) => {
        if (this._selectedElements.filter((f) => f.id == location.id).length < 1) {
          console.log('onChange tree', this.treeData);
          this._selectedElements.push(location);
          this.selectTreeNode(location, this.treeData);
        }
      });
    }
    if (this.selectedElements) {
      this.treeComponent.temporarySelectedElements = [...this.selectedElements];
    }
    this.treeComponent.withPercentage = this.withPercentage;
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
          this.treeComponent.selectedElements.push({ ...node });
          // this.treeComponent.clones.push({...node});
        } else {
          node.displayLabel = node.label;
          this.treeComponent.selectedElements.push({ ...node });
          // this.treeComponent.clones.push({...node});
        }
      } else {
        if (node.children != undefined) {
          this.selectTreeNode(location, node.children);
        }
      }
    });
    this.treeComponent.selectedElements = [...this.treeComponent.selectedElements];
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
      this._selectedElements.push(location);
    }
  }

  removeElement(node: any) {
    if (this.withPercentage) {
      const index0 = this._selectedElements.findIndex((location) => location.locationDto.id == node.id);

      if (index0 !== -1) {
        this._selectedElements.splice(index0, 1);
      }
    } else {
      const index0 = this._selectedElements.findIndex((location) => location.id == node.id);

      if (index0 !== -1) {
        this._selectedElements.splice(index0, 1);
      }
    }
  }

  updateElement(node: any) {
    if (this.withPercentage) {
      this._selectedElements
        .filter((location) => location.locationDto.id == node.id)
        .map((location) => {
          location.percent = Number(node.data);
          this.updatePercTreeSelectedElts(location);
        });
    }
  }

  updatePercTreeSelectedElts(location) {
    console.log('this.treeComponent.selectedElements=>', this.treeComponent.selectedElements);
    this.treeComponent.selectedElements
      .filter((node) => node.id == location.locationDto.id)
      .forEach((loc) => {
        loc.data = location.percent;
        let fixedpercent = Number(location.percent.toFixed(2));
        loc.displayLabel = `${location.locationDto.name} ${fixedpercent}%`;
        if (!isNil(loc?.parent)) {
          loc.parent.children.forEach((child) => {
            if (child.id == loc.id) {
              child.data = location.percent;
              child.displayLabel = `${location.locationDto.name} ${fixedpercent}%`;
            }
          });
        }
      });
  }

  validateTotalPercentage() {
    if (this.withPercentage) {
      let totalPercentage: number = 0;
      let atLeastOne: boolean = false;
      console.log(this._selectedElements);
      let nodeVisted = new Map<number, boolean>();
      if (this._selectedElements.length !== 0) {
        this._selectedElements.forEach((location) => {
          if (!nodeVisted.has(location.locationDto.id)) {
            totalPercentage += location.percent;
            if (location.percent > 0) atLeastOne = true;
            nodeVisted.set(location.locationDto.id, true);
          }
        });
        this.validTotalPercentage = Math.round(totalPercentage) == 100 || (totalPercentage == 0 && !atLeastOne);
        console.log(this.validTotalPercentage);
      } else {
        this.validTotalPercentage = true;
      }

      this.treeComponent.validTotalPercentage = this.validTotalPercentage;
      this.isValid.emit(this.validTotalPercentage);
    }
  }

  resetTree() {
    this.treeComponent.selectedElements.map((element) => {
      this.treeComponent.unselectNode(element.id, this.treeData);
    });
    this.treeComponent.selectedElements = [];
  }

  selectNodeOfSavedSearch(nodeIdList: number[]) {
    let updatedNode = [];
    this.resetTree();
    nodeIdList.forEach((nodeId) => {
      this.treeComponent.selectNode(nodeId, this.treeComponent.treeData);
    });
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
    this.treeComponent.buildTreePaths(this.treeComponent.treeData);
  }
}
