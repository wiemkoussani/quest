import { Directive, Input, TemplateRef } from '@angular/core';

@Directive({
  selector: '[appTableButtons]',
})
export class TableButtonsDirective {
  constructor(public templateRef: TemplateRef<unknown>) {}

  @Input() headerName: string;
  @Input() buttonNumber: number;
}
