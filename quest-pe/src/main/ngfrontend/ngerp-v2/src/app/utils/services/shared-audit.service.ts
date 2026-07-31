import { ElementRef, Injectable, Renderer2 } from '@angular/core';
import { PARENT_COMPONENTS } from 'utils-lib';
import { isNil } from 'lodash';

import { AuditEntityState } from '../models/audit-entity-state';

@Injectable({
  providedIn: 'root',
})
export class SharedAuditService {
  initializeState(field: any) {
    this.state = new AuditEntityState({}, field);
    this.setEntityField(field);
  }

  setEntityField(field: any) {
    if (this.state?.entityField != null && field != null) {
      this.state.entityField = field;
    }
  }

  private state: AuditEntityState;

  constructor() {}
  addChildEntityState(field: any, entity: any) {
    if (isNil(this.state)) this.state = new AuditEntityState({}, field);
    this.state.entityState.childEntitiesStates.set(field, { ...entity });
  }
  setParententityState(entity: any, field) {
    this.setState(entity, field);
  }
  getParententityState(): any {
    return this.state.entityState.parentEntityState;
  }
  getChildEntityState(field: any): any {
    return this.state?.entityState.childEntitiesStates.get(field);
  }

  getState(): any {
    return this.state.entityState;
  }

  setState(parententityState: any, field: string) {
    this.state = new AuditEntityState(parententityState, field);
  }
  isParent(name: string): boolean {
    return PARENT_COMPONENTS.includes(name);
  }
  getEntityField(): string {
    return this.state?.entityField;
  }

  getCalledFn(): any[] {
    return this.state.calledFnNames;
  }

  setCalledFn(fn: any) {
    this.state.calledFnNames = [...fn];
  }

  public makeReadOnly(renderer: Renderer2, elRef: ElementRef, entityField = this.state?.entityField) {
    let headerElsTagButton = elRef.nativeElement.getElementsByTagName('button');
    let headerElsClass = elRef.nativeElement.getElementsByClassName('form-group');
    let headerElsScroller = elRef.nativeElement.getElementsByClassName('ui-table-scrollable-wrapper');
    let operations = elRef.nativeElement.getElementsByClassName('operation-btn');
    let headerElsTagRadioButton = elRef.nativeElement.getElementsByTagName('p-radiobutton');
    let headerElsTagPcheckbox = elRef.nativeElement.getElementsByTagName('p-checkbox');
    let elsClass = elRef.nativeElement.getElementsByClassName('revision');
    let headerElsCustomFields = elRef.nativeElement.getElementsByTagName('app-form-renderer');

    const paginatorButtons = elRef.nativeElement.querySelectorAll('.p-paginator button');
    const filterButtons = elRef.nativeElement.querySelectorAll(
      'button[icon="pi pi-filter"], button[icon="fa fa-filter"]',
    );
    const speedDialButtons = elRef.nativeElement.querySelectorAll('p-speedDial button');

    headerElsTagButton = Array.from(headerElsTagButton).filter((button) => {
      return (
        !Array.from(paginatorButtons).includes(button) &&
        !Array.from(filterButtons).includes(button) &&
        !Array.from(speedDialButtons).includes(button)
      );
    });

    var i;
    for (
      i = 0;
      i < headerElsClass.length &&
      entityField !== 'dealOverview' &&
      entityField !== 'committee' &&
      entityField !== 'deal';
      i++
    ) {
      renderer.setStyle(headerElsClass[i], 'pointer-events', 'none');
    }
    for (
      i = 0;
      i < headerElsTagButton.length &&
      entityField !== 'metric' &&
      entityField !== 'capTable' &&
      entityField !== 'contact';
      i++
    ) {
      renderer.setStyle(headerElsTagButton[i], 'display', 'none');
    }
    for (i = 0; i < headerElsScroller.length; i++) {
      renderer.setStyle(headerElsScroller[i], 'pointer-events', 'auto');
    }
    for (i = 0; i < headerElsTagRadioButton.length; i++) {
      renderer.setStyle(headerElsTagRadioButton[i], 'pointer-events', 'none');
    }
    for (i = 0; i < headerElsTagPcheckbox.length; i++) {
      renderer.setStyle(headerElsTagPcheckbox[i], 'pointer-events', 'none');
    }
    for (i = 0; i < elsClass.length; i++) {
      renderer.setStyle(elsClass[i], 'display', 'none');
    }
    for (i = 0; i < operations.length; i++) {
      renderer.setStyle(operations[i], 'pointer-events', 'none');
    }
    for (i = 0; i < headerElsCustomFields.length; i++) {
      renderer.setStyle(headerElsCustomFields[i], 'pointer-events', 'none');
    }
  }
}
