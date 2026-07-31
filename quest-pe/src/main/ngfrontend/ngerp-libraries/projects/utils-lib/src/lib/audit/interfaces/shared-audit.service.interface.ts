import { ElementRef, Renderer2 } from '@angular/core';

export interface SharedAuditServiceInterface {
  getParententityState(): any;
  setEntityField(field: any);
  isParent(name: string): boolean;
  getEntityField(): string;
  setCalledFn(fn: any);
  getChildEntityState(field: any): any;
  getEntityField(): string;
  getCalledFn(): any[];
  makeReadOnly(renderer: Renderer2, elRef: ElementRef, entityField?: any);
  setParententityState(entity: any, field);
  addChildEntityState(field: any, entity: any);
}
