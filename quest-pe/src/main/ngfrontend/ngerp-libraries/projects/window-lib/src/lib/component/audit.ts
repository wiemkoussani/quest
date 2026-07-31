import { Component, AfterViewInit, OnInit, ElementRef, Renderer2 } from '@angular/core';

@Component({
  template: '',
})
export class Audit {
  componentByEntityMap: Map<string, any> = new Map();
  constructor() {}
  static entityData: any;

  changeEntityValue(): void {
    this.loadEntityAudit();
    if (this['data'].readOnly == true) {
      let utils = this.componentByEntityMap.get(this['data'].entityName);
      this[utils.field] = utils.entity;
      // this.makeReadOnly(this['elementRef'],this['renderer'])
    }
    console.log('Audit  onAfterContentInit methode reaonly:', this['data'].readOnly, 'Investor: ', this['investor']);
  }

  loadEntityAudit = function () {
    this.componentByEntityMap.set('Investor', {
      field: 'investor',
      readOnly: this['data'].readOnly,
      entity: this['data'].investor,
    });
  };

  makeReadOnly(elRef: ElementRef, renderer: Renderer2) {
    let headerElsTagButton = elRef.nativeElement.getElementsByTagName('button');
    let headerElsClass = elRef.nativeElement.getElementsByClassName('form-group');
    let headerElsScroller = elRef.nativeElement.getElementsByClassName('ui-table-scrollable-wrapper');
    let headerElsTagPradioButton = elRef.nativeElement.getElementsByTagName('p-radiobutton');

    var i;
    for (i = 0; i < headerElsClass.length; i++) {
      renderer.setStyle(headerElsClass[i], 'pointer-events', 'none');
    }
    for (i = 0; i < headerElsTagButton.length; i++) {
      renderer.setStyle(headerElsTagButton[i], 'display', 'none');
    }
    for (i = 0; i < headerElsScroller.length; i++) {
      renderer.setStyle(headerElsScroller[i], 'pointer-events', 'auto');
    }
    for (i = 0; i < headerElsTagPradioButton.length; i++) {
      renderer.setStyle(headerElsTagPradioButton[i], 'pointer-events', 'none');
    }
  }
}
