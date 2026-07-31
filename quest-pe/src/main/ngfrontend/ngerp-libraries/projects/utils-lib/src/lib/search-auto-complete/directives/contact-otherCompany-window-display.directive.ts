import { Directive, NgModule, Input, HostListener, Output, EventEmitter, Optional, Inject } from '@angular/core';

import { WindowDisplayDirectiveConfiguration } from '../models/window-display-directive-configuration';

@Directive({
  selector: '[contact-otherCompany-window-display]',
  exportAs: 'contactOtherCompanyWindowDisplay',
})
export class ContactOtherCompanyWindowDisplayDirective {
  @Input() dataInput: WindowDisplayDirectiveConfiguration;
  @Input() entity: any;
  @Input() relatedEntity: any;
  @Output() entityChange: EventEmitter<any> = new EventEmitter();

  constructor(
    @Optional() @Inject('ContactOtherCompanyWindowDisplayService') private contactOtherCompanyWindowDisplayService: any,
  ) {}

  @HostListener('click') onclick() {
    this.contactOtherCompanyWindowDisplayService.dataInput = this.dataInput;
    this.contactOtherCompanyWindowDisplayService.entity = this.entity;
    this.contactOtherCompanyWindowDisplayService.relatedEntity = this.relatedEntity;
    this.contactOtherCompanyWindowDisplayService.entityChange = this.entityChange;
    this.contactOtherCompanyWindowDisplayService.onclick();
  }
}

@NgModule({
  declarations: [ContactOtherCompanyWindowDisplayDirective],
  exports: [ContactOtherCompanyWindowDisplayDirective],
})
export class ContactOtherCompanyWindowDisplayDirectiveModule {}
