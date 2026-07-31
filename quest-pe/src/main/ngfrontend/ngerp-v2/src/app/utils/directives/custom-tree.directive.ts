import {
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Input,
  NgModule,
  Output,
  SimpleChanges,
  ViewContainerRef,
} from '@angular/core';
import { CustomTreeComponent, TreeConverter } from 'utils-lib';
import { Subject } from 'rxjs';

@Directive({
  selector: '[appCustomTree]',
})
export class CustomTreeDirective {
  @Input() icon: string;
  @Input() selectedElements: any[];
  @Input() onlyLowestLevel: boolean = false;
  @Input() withPercentage: boolean = false;
  @Input() editMode: boolean = false;
  @Input() singleSelection: boolean = false;
  _suggestions: any[] = [];
  @Input() set suggestions(value) {
    this._suggestions = value;
    this.treeData = this.treeConverter.toTreeCustom(this.suggestions);
    this.treeComponent.treeData = this.treeData;
    this.treeComponent.icon = this.icon;
  }
  get suggestions() {
    return this._suggestions;
  }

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

  constructor(private container: ViewContainerRef, private cfr: ComponentFactoryResolver) {
    const treeFactory = this.cfr.resolveComponentFactory(CustomTreeComponent);
    const treeComponentRef = this.container.createComponent(treeFactory);
    this.treeComponent = treeComponentRef.instance;
    this.treeComponent.type = 'category';
    // this.globalDocumentsService.getCategories().subscribe(data => {
    //   this.treeData = this.treeConverter.toTreeCategory(data);
    //   this.treeComponent.treeData = this.treeData;
    // });
    this.treeComponent._updateSelectedElements.subscribe((updateConfig) => {
      if (updateConfig.operation == 'add') this.addElement(updateConfig.node);
      else if (updateConfig.operation == 'remove') this.removeElement(updateConfig.node);
      else if (updateConfig.operation == 'update') this.updateElement(updateConfig.node);

      this.selectedElementsChange.emit(this._selectedElements);
      this.validateTotalPercentage();
    });
  }

  ngOnChanges(changes: SimpleChanges) {
    // this.globalDocumentsService.getCategories().subscribe(data => {
    //   if (this.init)
    //     this.treeData = this.treeConverter.toTreeCategory(data);
    //   this.init = false;
    //   this.treeComponent.treeData = this.treeData;
    //   this._selectedElements = [];
    //   this.resetTree();
    //   if(this.singleSelection == true){
    //     if(changes.selectedElements.currentValue.length > 0)
    //       this.selectTreeNode(changes.selectedElements.currentValue[0], this.treeData);
    //     else this.resetTree();
    //   } else {
    //     if (changes.selectedElements.currentValue.length != 0 && this.editMode){
    //       changes.selectedElements.currentValue.map(element => {
    //         if(!this._selectedElements.includes(element)){
    //           this._selectedElements.push(element);
    //           this.selectTreeNode(element, this.treeData);
    //         }
    //       });
    //
    //     }
    //   }
    // });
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
  declarations: [CustomTreeDirective],
  exports: [CustomTreeDirective],
})
export class CustomTreeDirectiveModule {}
