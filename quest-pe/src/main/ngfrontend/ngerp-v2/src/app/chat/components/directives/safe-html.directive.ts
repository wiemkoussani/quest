import { Directive, ElementRef, Input, OnChanges } from '@angular/core';
@Directive({
  selector: '[safeHtml]'
})
export class SafeHtmlDirective implements OnChanges {
  @Input() safeHtml: string;

  constructor(private el: ElementRef) {}

  ngOnChanges() {
    if (this.safeHtml) {
      this.el.nativeElement.innerHTML = this.safeHtml;
    }
  }
}
