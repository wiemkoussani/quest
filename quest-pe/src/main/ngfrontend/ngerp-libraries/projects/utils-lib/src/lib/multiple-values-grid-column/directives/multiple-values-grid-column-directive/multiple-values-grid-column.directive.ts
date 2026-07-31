import { ComponentFactoryResolver, Directive, EventEmitter, Input, Output, ViewContainerRef } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { WindowConfigService, WindowService } from 'window-lib';
import {
  classModeEnum,
  MultipleValuesGridColumnComponent,
} from '../../components/multiple-values-grid-component/multiple-values-grid-column.component';

@Directive({
  selector: '[multiple-values-grid-column]',
  exportAs: 'multipleValuesGridColumn',
})
export class MultipleValuesGridColumnDirective {
  sanitizer: DomSanitizer;
  windowService: WindowService;
  windowConfigService: WindowConfigService;
  multipleValuesGridColumnComponent: MultipleValuesGridColumnComponent;
  _classMode: classModeEnum = classModeEnum.simple;
  @Output()
  onComponentClick = new EventEmitter<boolean>();

  /**
   * please provide an object with {id:number,name:string}
   * @param val
   */
  @Input() set valuesGridColumns(val: any[]) {
    this.multipleValuesGridColumnComponent.valuesGridColumnList = val;
  }

  /** @deprecated
   * please not use it in future dev
   * */
  @Input() set secondNameToBeExtracted(val) {
    this.multipleValuesGridColumnComponent.secondNameToBeExtracted = val;
  }

  @Input() set classMode(classMode: classModeEnum) {
    this.multipleValuesGridColumnComponent.classMode = classMode;
  }

  constructor(private container: ViewContainerRef, private cfr: ComponentFactoryResolver) {
    this.multipleValuesGridColumnComponent = new MultipleValuesGridColumnComponent(this.sanitizer);
    let multipleValuesGridColumnFactory = this.cfr.resolveComponentFactory(MultipleValuesGridColumnComponent);
    let multipleValuesGridColumnComponentRef = this.container.createComponent(multipleValuesGridColumnFactory);
    this.multipleValuesGridColumnComponent = multipleValuesGridColumnComponentRef.instance;
    this.multipleValuesGridColumnComponent.classMode = this._classMode;
    this.multipleValuesGridColumnComponent.onComponentClick.subscribe((clickedElement) =>
      this.onComponentClick.emit(clickedElement),
    );
  }
}
