import { Directive, ViewContainerRef, ComponentFactoryResolver, Input, NgModule } from '@angular/core';
import { MultipleValuesGridColumnComponent } from '../components/multiple-values-grid-column/multiple-values-grid-column.component';
import { DomSanitizer } from '@angular/platform-browser';

@Directive({
  selector: '[multiple-values-grid-column]',
  exportAs: 'multipleValuesGridColumn',
})
export class MultipleValuesGridColumnDirective {
  //sanitizer: DomSanitizer;
  multipleValuesGridColumnComponent: MultipleValuesGridColumnComponent = new MultipleValuesGridColumnComponent(
    this.sanitizer,
  );

  constructor(
    private container: ViewContainerRef,
    private cfr: ComponentFactoryResolver,
    private sanitizer: DomSanitizer,
  ) {
    const multipleValuesGridColumnFactory = this.cfr.resolveComponentFactory(MultipleValuesGridColumnComponent);
    const multipleValuesGridColumnComponentRef = this.container.createComponent(multipleValuesGridColumnFactory);
    this.multipleValuesGridColumnComponent = multipleValuesGridColumnComponentRef.instance;
  }

  @Input() set valuesGridColumns(val) {
    this.multipleValuesGridColumnComponent.valuesGridColumnList = val;
  }
}
@NgModule({
  declarations: [MultipleValuesGridColumnDirective],
  exports: [MultipleValuesGridColumnDirective],
})
export class MultipleValuesGridColumnDirectiveModule {}
