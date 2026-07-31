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
  ViewContainerRef,
} from '@angular/core';
import { Subject, noop } from 'rxjs';
import { isNil } from 'lodash';
import { PortfolioServiceInterface } from '../../countries-tree-directive/Interfaces/portfolio.service.interface';
import { DealServiceInterface } from '../../countries-tree-directive/Interfaces/deal.service.interface';
import { ParameterStorageServiceInterface } from '../../countries-tree-directive/Interfaces/parameter-storage.service.interface';
import { FeatureToggleServiceInterface } from '../interfaces/feature-toggle-service.interface';
import { CustomTreeComponent } from '../../countries-tree-directive/Components/custom-tree/custom-tree.component';
import { TreeConverter } from '../../countries-tree-directive/services/tree-converter';
@Directive({
  selector: '[sectors-tree]',
  exportAs: 'SectorsTree',
})
export class SectorsTreeDirective implements OnInit, AfterContentInit, OnChanges {
  @Input() onlyLowestLevel: boolean = false;
  @Input() withPercentage: boolean = false;
  @Input() editMode: boolean = false;
  @Input() selectedElements: any[];
  @Input() data: any[];
  @Input() addSubElements: boolean = false;
  @Output() tree: EventEmitter<CustomTreeComponent> = new EventEmitter();
  @Output() selectedElementsChange: EventEmitter<any> = new EventEmitter();
  @Output() isValid: EventEmitter<boolean> = new EventEmitter();
  @Output() sectorChanged: EventEmitter<any> = new EventEmitter();

  treeComponent: CustomTreeComponent = new CustomTreeComponent();
  treeData: any[] = [];
  maxCallStack: number = 0;
  validTotalPercentage: boolean = true;
  sectors: any[] = [];
  treeConstructionObs: Subject<any> = new Subject();
  _selectedElements: any[] = [];
  treeConverter = new TreeConverter();
  init: boolean = true;

  constructor(
    private container: ViewContainerRef,
    private cfr: ComponentFactoryResolver,
    @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
    @Inject('DealService') private dealService: DealServiceInterface,
    @Inject('PortfolioService') private portfolioService: PortfolioServiceInterface,
    @Inject('ParameterStorageService') private parameterStorageService: ParameterStorageServiceInterface,
  ) {
    const treeFactory = this.cfr.resolveComponentFactory(CustomTreeComponent);
    const treeComponentRef = this.container.createComponent(treeFactory);
    this.treeComponent = treeComponentRef.instance;
    this.treeComponent.type = 'sector';
    this.tree.emit();
    this.treeComponent._updateSelectedElements.subscribe((updateConfig) => {
      if (updateConfig.operation == 'add') this.addElement(updateConfig.node);
      else if (updateConfig.operation == 'remove') this.removeElement(updateConfig.node);
      else if (updateConfig.operation == 'update') this.updateElement(updateConfig.node);
      this.selectedElementsChange.emit(this._selectedElements);
      this.validateTotalPercentage();
    });
  }

  ngOnInit(): void {}

  ngOnChanges(changes: any) {
    if (this.init) {
      let res: any = {
        ...this.treeConverter.toTreeSector(
          this.parameterStorageService.dealFilterParameters.sectors,
          this.onlyLowestLevel,
        ),
      };
      this.treeData = res.treeData;
      this.sectors = res.sectors;
      this.init = false;
    }
    this.treeComponent.withPercentage = this.withPercentage;
    this.detectChanges(changes);
  }

  private detectChanges(changes: any) {
    if (changes.selectedElements) {
      if (changes.selectedElements.currentValue?.length > 0 && this.editMode && this.maxCallStack < 2) {
        changes.selectedElements.currentValue.map((location) => {
          this.treeComponent.treeData = this.treeData;
          this.tree.emit(this.treeComponent);
          if (this.selectedElements.length != 0 && this.editMode && this.maxCallStack < 2) {
            this.selectedElements.map((location) => {
              if (!this._selectedElements.includes(location)) {
                this._selectedElements.push(location);
                this.selectTreeNode(location, this.treeData);
                this.maxCallStack++;
              }
            });
          }
        });
      }
    }
  }

  ngAfterContentInit() {
    this.treeComponent.withInput = this.withPercentage;
    this.treeComponent.treeData = this.treeData;
    this.treeComponent.searchArray = this.sectors;
    this.validateTotalPercentage();
    this.tree.emit(this.treeComponent);
  }

  selectTreeNode(sector: any, tree: any[]) {
    let id = this.withPercentage ? sector.sectorDto.id : sector.id;
    tree.map((node) => {
      if (node.id == id) {
        node.selectable = true;
        if (this.withPercentage) {
          node.data = sector.percent;
          node.displayLabel = `${node.label} ${sector.percent}%`;
          if (this.treeComponent.selectedElements.find((el) => el.id == id) == undefined) {
            this.treeComponent.selectedElements.push({ ...node });
          }
        } else {
          node.displayLabel = node.label;
          this.treeComponent.selectedElements.push({ ...node });
        }
        if (isNil(node.children) || node.children.length == 0) {
          sector.sectorDto.isParent = false;
        } else {
          sector.sectorDto.isParent = true;
        }
      } else {
        if (node.children != undefined) {
          this.selectTreeNode(sector, node.children);
        }
      }
    });
    this.treeComponent.selectedElements = [...this.treeComponent.selectedElements];
  }

  addElement(node: any) {
    if (this.withPercentage) {
      let sector: any = { sectorDto: {} };
      sector.sectorDto.id = node.id;
      sector.sectorDto.name = node.name ? node.name : node.label;
      sector.sectorDto.isParent = node.children != null && node.children.length > 0;

      sector.percent = 0;
      if (this._selectedElements.find((el) => el.sectorDto.id == node.id) == undefined) {
        this._selectedElements.push(sector);
      }
    } else {
      let sector: any = {};
      sector.id = node.id;
      sector.name = node.label;
      this._selectedElements.push(sector);
      this.addSubElements ? this.addSubSectors(node) : noop();
    }
    this.sectorChanged.emit({ node, type: 'add' });
    this.isValid.emit(false);
  }

  addSubSectors(node) {
    if (!isNil(node.children))
      node.children.map((sector) => {
        sector.displayLabel = sector.label;
        sector.selectable = true;
        this.treeComponent.selectedElements.push({ ...sector });
        this._selectedElements.push({ id: sector.id, name: sector.label });
        this.addSubSectors(sector);
      });
  }

  removeElement(node: any) {
    console.log('deleted node', node.label);
    console.log(`selected`);
    console.log(this._selectedElements);

    if (this.withPercentage) {
      let index = this.sectors.findIndex((sector) => sector.id == node.id);
      if (this.sectors[index]) {
        this.sectors[index].displayLabel = this.sectors[index].label;
      }
      const index0 = this._selectedElements.findIndex((sector) => sector.sectorDto.id === node.id);

      if (index0 !== -1) {
        this._selectedElements.splice(index0, 1);
      }
    } else {
      const index0 = this._selectedElements.findIndex((sector) => sector.id == node.id);

      if (index0 !== -1) {
        this._selectedElements.splice(index0, 1);
      }
      this.sectorChanged.emit({ node, type: 'remove' });
      this.isValid.emit(false || this._selectedElements.length == 0);
    }
  }

  updateElement(node: any) {
    if (this.withPercentage) {
      this._selectedElements.forEach((sector) => {
        if (sector.sectorDto.id == node.id) {
          sector.percent = Number(node.data);
          this.updatePercTreeSelectedElts(sector);
        }
      });
    }
  }

  updatePercTreeSelectedElts(sector) {
    this.treeComponent.selectedElements
      .filter((node) => node.id == sector.sectorDto.id)
      .forEach((sect) => {
        sect.data = sector.percent;
        let fixedpercent = Number(sector.percent.toFixed(2));
        sect.displayLabel = `${sector.sectorDto.name} ${fixedpercent}%`;
        if (!isNil(sect?.parent)) {
          sect.parent.children.forEach((child) => {
            if (child.id == sect.id) {
              child.data = sector.percent;
              child.displayLabel = `${sector.sectorDto.name} ${fixedpercent}%`;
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

      if (this._selectedElements.length !== 0) {
        this._selectedElements.forEach((sector) => {
          if (!sector.sectorDto.isParent) {
            totalPercentage += sector.percent;
            if (sector.percent > 0) atLeastOne = true;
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
    this.treeComponent.temporarySelectedElements = [];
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
