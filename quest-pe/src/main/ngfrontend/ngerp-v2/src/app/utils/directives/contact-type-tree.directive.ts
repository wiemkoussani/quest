import {
  AfterContentInit,
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Input,
  NgModule,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
  ViewContainerRef,
} from '@angular/core';
import { Subject } from 'rxjs';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { DealService } from 'src/app/deal/services/deal.service';
import { PortfolioService } from 'src/app/portfolio-company/services/portfolio.service';
import { isNil } from 'lodash';
import { CustomTreeComponent, TreeConverter } from 'utils-lib';
import { ParameterStorageService } from '../services/parameter-storage.service';

@Directive({
  selector: '[contacts-type-tree]',
  exportAs: 'ContactTypeTree',
})
export class ContactTypeTreeDirective implements OnInit, AfterContentInit, OnChanges {
  @Input() onlyLowestLevel: boolean = true;
  @Input() editMode: boolean = false;
  @Input() withPercentage: boolean = false;
  @Input() defaultType: string;

  @Output() tree: EventEmitter<CustomTreeComponent> = new EventEmitter();
  @Output() selectedElementsChange: EventEmitter<any> = new EventEmitter();
  @Output() isValid: EventEmitter<boolean> = new EventEmitter();

  treeConverter = new TreeConverter();
  treeComponent: CustomTreeComponent = new CustomTreeComponent();
  treeData: any[] = [];
  types: any[] = [];
  maxCallStack: boolean = true;
  validTotalPercentage: boolean = true;
  init: boolean = true;
  subject = new Subject<any[]>();
  _selectedElements: any[] = [];

  @Input() selectedElements: any[];

  constructor(
    private container: ViewContainerRef,
    private cfr: ComponentFactoryResolver,
    private contactService: ContactService,
    private dealService: DealService,
    private portfolioService: PortfolioService,
    private parameterStorageService: ParameterStorageService,
  ) {
    const treeFactory = this.cfr.resolveComponentFactory(CustomTreeComponent);
    const treeComponentRef = this.container.createComponent(treeFactory);
    this.treeComponent = treeComponentRef.instance;
    this.treeComponent.type = 'category';
    this.treeComponent._updateSelectedElements.subscribe((updateConfig) => {
      if (updateConfig.operation == 'add') this.addElement(updateConfig.node);
      else if (updateConfig.operation == 'remove') this.removeElement(updateConfig.node);
      else if (updateConfig.operation == 'update') this.updateElement(updateConfig.node);
      this.selectedElementsChange.emit(this._selectedElements);
    });
  }
  ngOnInit(): void {}

  ngOnChanges(changes: SimpleChanges) {
    if (this.init) {
      let data = this.parameterStorageService.contactFilterParameters;
      this.treeData = [...this.treeConverter.toTreeContactTypes(data['types'], this.defaultType)];
      this.types = data.types;
      this.treeComponent.searchArray = this.types;
      if (isNil(this.treeComponent.treeData) || this.treeComponent.treeData.length == 0)
        this.treeComponent.treeData = this.treeData;
      this.init = false;
    }
  }

  ngAfterContentInit(): void {
    this.treeComponent.withInput = false;
    this.tree.emit(this.treeComponent);
  }

  selectTreeNode(type: any, tree: any[]) {
    let id = type.id;
    tree.map((node) => {
      if (node.id == id) {
        node.selectable = true;
        node.displayLabel = node.label;
        this.treeComponent.selectedElements.push({ ...node });
      } else {
        if (node.children != undefined) {
          this.selectTreeNode(location, node.children);
        }
      }
    });
  }

  addElement(node: any) {
    let type: any = {};
    type.id = node.id;
    type.value = node.label;
    if (!isNil(node?.parent)) {
      if (node.parent.label == 'Investor') {
        type.type = 'INVESTOR_CATEGORY';
      }
      if (node.parent.label == 'Other') {
        type.type = 'OTHER_COMPANY_TYPE';
      }
    }
    this._selectedElements.push(type);
  }

  removeElement(node: any) {
    const index = this._selectedElements.findIndex((type) => type.id == node.id);
    if(index != -1) {
      this._selectedElements.splice(index, 1);
    }

  }

  updateElement(node: any) {}

  resetTree() {
    this.treeComponent.selectedElements.map((element) => {
      this.treeComponent.unselectNode(element.id, this.treeData);
    });
    this.treeComponent.selectedElements = [];
  }
  selectElements(idList: number[]) {
    let updatedNode = [];
    this.resetTree();
    idList.forEach((id) => {
      this.treeComponent.selectNode(id, this.treeComponent.treeData);
    });
    idList.forEach((id) => {
      this.treeComponent.extractRealNodeListFromTree(id, this.treeComponent.treeData, updatedNode);
      console.log(updatedNode);
    });
    let update = updatedNode.map((item) => ({ ...item, displayLabel: item.label }));
    update.forEach((item) => {
      if (!isNil(item?.parent)) {
        item.parent.children.forEach((child) => {
          child.displayLabel = child.label;
        });
      }
    });

    this.treeComponent.selectedElements = update;
    this.treeComponent.buildTreePaths(this.treeComponent.treeData);

  }
}

@NgModule({
  declarations: [ContactTypeTreeDirective],
  exports: [ContactTypeTreeDirective],
  providers: [ContactService],
})
export class ContactTypeTreeDirectiveModule {}
