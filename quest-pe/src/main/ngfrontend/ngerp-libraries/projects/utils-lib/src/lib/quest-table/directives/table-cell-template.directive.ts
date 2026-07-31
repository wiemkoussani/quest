import { Directive, Input, TemplateRef } from '@angular/core';

@Directive({
  selector: '[qTemplate]',
})
export class DataCellTemplate {
  @Input('qTemplate') name: string;

  constructor(public template: TemplateRef<any>) {}
  getType(): string {
    return this.name;
  }
}
