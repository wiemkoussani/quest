import { HtmlRendererService } from '../../services/html-renderer.service';
import { Directive, ElementRef, Input, OnChanges, NgZone } from '@angular/core';
import { FormattedContent } from '../../../ia-chat/models/FormattedContent';

@Directive({ selector: '[dynamicHtml]' })
export class DynamicHtmlDirective implements OnChanges {
  @Input() dynamicHtml: FormattedContent | null = null;

  constructor(private el: ElementRef, private zone: NgZone, private renderer: HtmlRendererService) {}

  ngOnChanges(): void {
    if (!this.dynamicHtml) return;
    this.render();
  }

  private render(): void {
    const container: HTMLElement = this.el.nativeElement;
    container.innerHTML = this.renderer.render(this.dynamicHtml!);
  }
}