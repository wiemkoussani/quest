import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';
import { AccordionComponent } from '../components/builder/components/accordion/accordion.component';

@Injectable({
  providedIn: 'root',
})
export class ContainerService {
  containers = [
    {
      icon: 'pi pi-table',
      label: 'Accordion',
      type: 'AccordionComponent',
      class: AccordionComponent,
    },
  ];
  items: any[] = [];
  selectedContainer = new Subject<any>();
  $selectedContainer = this.selectedContainer.asObservable();
  constructor() {}
  getContainers() {
    return this.containers;
  }
  fetchClass(item) {
    return this.containers.filter((c) => c.type === item.type)[0].class;
  }
  selectContainer(item) {
    this.selectedContainer.next(item);
  }
}
