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
import { CustomTreeComponent } from '../components/custom-tree/custom-tree.component';
import { Subject } from 'rxjs';
//import { C } from "@angular/core/src/render2";
import { DocumentService } from 'src/app/documents/services/document.service';
import { TreeConverter } from '../converters/tree-converter';
import { DealService } from 'src/app/portfolio/services/deal.service';

@Directive({
  selector: '[categories-tree]',
  exportAs: 'CategoriesTree',
})
export class CategoriesTreeDirective implements OnInit, AfterContentInit, OnChanges {
  @Input() selectedElements: any[];
  @Input() onlyLowestLevel: boolean = false;
  @Input() withPercentage: boolean = false;
  @Input() editMode: boolean = false;
  @Input() singleSelection: boolean = false;
  @Input() treeType: string;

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
    private globalDocumentsService: DocumentService,
    private dealService: DealService,
  ) {
    const treeFactory = this.cfr.resolveComponentFactory(CustomTreeComponent);
    const treeComponentRef = this.container.createComponent(treeFactory);
    this.treeComponent = treeComponentRef.instance;
  }

  ngOnInit(): void {
    if (this.treeType == 'Category') {
      this.globalDocumentsService.getFoldersTree().subscribe((data) => {
        this.treeComponent.type = 'category';
        this.treeData = this.treeConverter.toTreeCategory(data);
        this.treeComponent.treeData = this.treeData;
        this.treeComponent._updateSelectedElements.subscribe((updateConfig) => {
          this.selectedElementsChange.emit(updateConfig);
        });
      });
    }
    if (this.treeType == 'Country') {
      this.dealService.getFilterParameter().subscribe((res) => {
        let data = res['countries'];
        this.treeComponent.type = 'category';
        this.treeData = this.treeConverter.toTreeCountry(data, false).treeData;
        this.treeComponent.treeData = this.treeData;
        this.treeComponent._updateSelectedElements.subscribe((updateConfig) => {
          this.selectedElementsChange.emit(updateConfig);
        });
      });
    }
    if (this.treeType == 'Sector') {
      this.dealService.getFilterParameter().subscribe((res) => {
        let data = res['sectors'];
        this.treeComponent.type = 'category';
        this.treeData = this.treeConverter.toTreeSector(data).treeData;
        this.treeComponent.treeData = this.treeData;
        this.treeComponent._updateSelectedElements.subscribe((updateConfig) => {
          this.selectedElementsChange.emit(updateConfig);
        });
      });
    }
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes.selectedElements.currentValue && changes.selectedElements.currentValue.length == 0) {
      this.resetTree();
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
          this.treeComponent.selectedElements.push(node);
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
      this._selectedElements.push(location);
    }
  }

  removeElement(node: any) {
    if (this.withPercentage) {
      this._selectedElements.splice(
        this._selectedElements.findIndex((location) => location.locationDto.id == node.id),
        1,
      );
    } else {
      this._selectedElements.splice(
        this._selectedElements.findIndex((location) => location.id == node.id),
        1,
      );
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

  resetTree() {
    this.treeComponent.selectedElements.map((element) => {
      this.treeComponent.unselectNode(element.id, this.treeData);
    });
    this.treeComponent.selectedElements = [];
  }
}

@NgModule({
  declarations: [CategoriesTreeDirective],
  exports: [CategoriesTreeDirective],
  providers: [],
})
export class CategoriesTreeDirectiveModule {}
