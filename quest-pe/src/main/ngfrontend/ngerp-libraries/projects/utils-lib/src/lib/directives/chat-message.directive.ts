import { Directive, ElementRef, Input } from '@angular/core';

@Directive({
  selector: '[messageRef]',
})
export class MessageRefDirective {
  @Input('messageRef') message: any;

  constructor(public elementRef: ElementRef) {}
}
