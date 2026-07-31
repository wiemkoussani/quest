import { Component, ComponentRef, ElementRef, Type } from '@angular/core';

export interface FormContainer {
  childrenViewContainerRef: ElementRef;
  childrenInstance: ComponentRef<any>[];
  append(componentType: Type<any>, label: string, initMode: boolean);
}
