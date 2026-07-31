import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  Output,
  Type,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { EditWrapperComponent } from '../../edit-wrapper/edit-wrapper.component';
import { FormContainer } from '../../../../models/form-container';
import { ItemService } from '../../../../services/item.service';
import { Subscription } from 'rxjs';
import { ContainerService } from 'src/app/custom-checklist-builder/services/container.service';

@Component({
  selector: 'app-accordion',
  templateUrl: './accordion.component.html',
  styleUrls: ['./accordion.component.css'],
})
export class AccordionComponent implements OnInit {
  @ViewChild('childrenViewContainerRef', { read: ViewContainerRef, static: true }) childrenViewContainerRef;
  @Output() onOrderChange = new EventEmitter();
  //childrenInstance: ComponentRef<any>[] = [];
  editWrapperInstances = [];
  isAddComponentContext = false;
  isAddCompoentButtonVisibile = true;
  displayAddContainer: boolean = false;
  schema = {
    input: false,
    label: 'New Accordion',
    type: 'AccordionComponent',
    mandatory: false,
    properties: {},
    components: [],
  };
  subscriptions = new Subscription();
  subscription: Subscription;
  constructor(
    private resolver: ComponentFactoryResolver,
    private itemsService: ItemService,
    private containerService: ContainerService,
  ) {}
  ngOnInit() {
    this.itemsService.$selectedItem.subscribe((item) => {
      if (this.isAddComponentContext) {
        const component = this.itemsService.fetchClass(item);
        this.append(component, null);
        this.isAddComponentContext = false;
      }
    });
  }

  addSubContainer() {
    const containerType = this.containerService.fetchClass(this.containerService.containers[0]);
    const containerInstance = this.append(containerType, null);
  }

  subscribe() {
    this.subscription = this.containerService.$selectedContainer.subscribe((item) => {
      if (item.isSubContainer) {
        //  if (!this.containerService.items.find(i => i.key == item.key)) {
        this.containerService.items.push({
          class: item.class,
          icon: item.icon,
          isSubContainer: item.isSubContainer,
          key: item.key,
          label: item.label,
          type: item.type,
        });
        console.log(this.containerService.items);

        const containerType = this.containerService.fetchClass(item);
        const containerInstance = this.append(containerType, null);
        //  }
      }
    });
  }

  append(componentType: Type<any>, default_schema: any, initMode: boolean = false) {
    /** this method render components either it's section or input based on componentType parameter **/
    const componentFactory = this.resolver.resolveComponentFactory(componentType);
    const editWrapperFactory = this.resolver.resolveComponentFactory(EditWrapperComponent);
    const editWrapperInstance = this.childrenViewContainerRef.createComponent(editWrapperFactory);
    this.editWrapperInstances.push(editWrapperInstance);
    const componentInstance = componentFactory.create(editWrapperInstance.injector);
    if (default_schema == null) {
      /** generate keys for each component  based on its type and date of its creation **/
      const timestamp = new Date().getTime().valueOf();
      componentInstance.instance.schema.key = `${componentInstance.instance.schema.type}${timestamp}`;
    } else {
      componentInstance.instance.schema = default_schema;
    }

    editWrapperInstance.instance.componentRef = componentInstance;
    /** for component (sections or inputs) delete operation**/

    this.subscriptions.add(
      editWrapperInstance.instance.close.subscribe(() => {
        editWrapperInstance.destroy();
        const index = this.schema.components.findIndex((el) => el.key == componentInstance.instance.schema.key);
        this.schema.components.splice(index, 1);
      }),
    );
    /** for component (sections or inputs)  move up operation**/

    this.subscriptions.add(
      editWrapperInstance.instance.onMoveUp.subscribe(() => {
        const index = this.schema.components.findIndex((element, index, array) => {
          return element.key == componentInstance.instance.schema.key;
        });
        this.array_move(this.schema.components, index, index - 1);
        this.rebuild();
      }),
    );
    /** for component (sections or inputs) move down  operation**/

    this.subscriptions.add(
      editWrapperInstance.instance.onMoveDown.subscribe(() => {
        const index = this.schema.components.findIndex((el) => el.key == componentInstance.instance.schema.key);
        this.array_move(this.schema.components, index, index + 1);
        this.rebuild();
      }),
    );
    //this.childrenInstance.push(componentInstance);
    if (!initMode) {
      this.schema.components.push(componentInstance.instance.schema);
    }
    if (this.subscription != undefined) this.subscription.unsubscribe();
    this.displayAddContainer = false;

    if (default_schema != null && default_schema.components != undefined) {
      default_schema.components.forEach((element) => {
        if (element.type == 'AccordionComponent') {
          this.buildChild(element, componentInstance);
        }
      });
      default_schema.components.forEach((child) => {
        if (child.type != 'AccordionComponent') {
          const childType = this.itemsService.fetchClass(child);
          // @ts-ignores
          const childFactory = this.resolver.resolveComponentFactory(childType);
          const editWrapperFactory = this.resolver.resolveComponentFactory(EditWrapperComponent);
          const editWrapperInstance =
            componentInstance.instance.childrenViewContainerRef.createComponent(editWrapperFactory);
          const childInstance = childFactory.create(editWrapperInstance.injector);
          childInstance.instance.schema = child;
          editWrapperInstance.instance.componentRef = childInstance;
          /** for input delete operation**/
          componentInstance.instance.subscriptions.add(
            editWrapperInstance.instance.close.subscribe(() => {
              editWrapperInstance.destroy();
              const index = componentInstance.instance.schema.components.indexOf(childInstance.instance.schema);
              componentInstance.instance.schema.components.splice(index, 1);
            }),
          );

          /** for input move up operation**/

          componentInstance.instance.subscriptions.add(
            editWrapperInstance.instance.onMoveUp.subscribe(() => {
              const index = componentInstance.instance.schema.components.indexOf(childInstance.instance.schema);
              componentInstance.instance.array_move(componentInstance.instance.schema.components, index, index - 1);
              componentInstance.instance.rebuild();
            }),
          );
          /** for input move down  operation**/

          componentInstance.instance.subscriptions.add(
            editWrapperInstance.instance.onMoveDown.subscribe(() => {
              const index = componentInstance.instance.schema.components.indexOf(childInstance.instance.schema);
              componentInstance.instance.array_move(componentInstance.instance.schema.components, index, index + 1);
              componentInstance.instance.rebuild();
            }),
          );
        }
      });
    }
  }

  array_move(arr, old_index, new_index) {
    if (new_index >= arr.length) {
      const lastEl = arr.pop();
      arr.unshift(lastEl);
    } else if (new_index < 0) {
      const firstEl = arr.shift();
      arr.push(firstEl);
    } else {
      this.swapArrayElements(arr, old_index, new_index);
    }
    return arr;
  }

  rebuild() {
    this.childrenViewContainerRef.clear();
    this.editWrapperInstances.forEach((instance) => instance.destroy());
    this.editWrapperInstances = [];
    this.subscriptions.unsubscribe();
    this.subscriptions = new Subscription();
    this.schema.components.forEach((c) => {
      if (c.type == 'AccordionComponent') {
        const component = this.containerService.fetchClass(c);
        this.append(component, c, true);
      }
      if (c.type != 'AccordionComponent') {
        const component = this.itemsService.fetchClass(c);
        this.append(component, c, true);
      }
    });
  }
  swapArrayElements = function (arr, indexA, indexB) {
    var temp = arr[indexA];
    arr[indexA] = arr[indexB];
    arr[indexB] = temp;
  };

  buildChild(childForm, containerRef: ComponentRef<any>) {
    const childType = this.containerService.fetchClass(childForm);
    // @ts-ignores
    const childFactory = this.resolver.resolveComponentFactory(childType);
    const editWrapperFactory = this.resolver.resolveComponentFactory(EditWrapperComponent);
    const editWrapperInstance = containerRef.instance.childrenViewContainerRef.createComponent(editWrapperFactory);
    const childInstance1 = childFactory.create(editWrapperInstance.injector);
    childInstance1.instance.schema = childForm;
    editWrapperInstance.instance.componentRef = childInstance1;
    /** for subsection   delete operation**/
    this.subscriptions.add(
      editWrapperInstance.instance.close.subscribe(() => {
        editWrapperInstance.destroy();
        const index = containerRef.instance.schema.components.indexOf(childInstance1.instance.schema);
        containerRef.instance.schema.components.splice(index, 1);
      }),
    );
    /** for subsection   move up operation**/

    this.subscriptions.add(
      editWrapperInstance.instance.onMoveUp.subscribe(() => {
        const index = containerRef.instance.schema.components.indexOf(childInstance1.instance.schema);
        this.array_move(containerRef.instance.schema.components, index, index - 1);
        containerRef.instance.rebuild();
      }),
    );
    /** for subsection   move down operation**/

    this.subscriptions.add(
      editWrapperInstance.instance.onMoveDown.subscribe(() => {
        const index = containerRef.instance.schema.components.indexOf(childInstance1.instance.schema);
        this.array_move(containerRef.instance.schema.components, index, index + 1);
        containerRef.instance.rebuild();
      }),
    );

    childForm.components.forEach((child) => {
      if (child.type == 'AccordionComponent') {
        this.buildChild(child, childInstance1);
      }
    });
    childForm.components.forEach((child) => {
      if (child.type != 'AccordionComponent') {
        const childType = this.itemsService.fetchClass(child);
        // @ts-ignores
        const childFactory = this.resolver.resolveComponentFactory(childType);
        const editWrapperFactory = this.resolver.resolveComponentFactory(EditWrapperComponent);
        const editWrapperInstance =
          childInstance1.instance.childrenViewContainerRef.createComponent(editWrapperFactory);
        const childInstance = childFactory.create(editWrapperInstance.injector);
        childInstance.instance.schema = child;
        editWrapperInstance.instance.componentRef = childInstance;

        /** for input delete operation**/

        childInstance1.instance.subscriptions.add(
          editWrapperInstance.instance.close.subscribe(() => {
            editWrapperInstance.destroy();
            const index = childInstance1.instance.schema.components.indexOf(childInstance.instance.schema);
            childInstance1.instance.schema.components.splice(index, 1);
          }),
        );
        /** for input  move up operation**/

        childInstance1.instance.subscriptions.add(
          editWrapperInstance.instance.onMoveUp.subscribe(() => {
            const index = childInstance1.instance.schema.components.indexOf(childInstance.instance.schema);
            childInstance1.instance.array_move(childInstance1.instance.schema.components, index, index - 1);
            childInstance1.instance.rebuild();
          }),
        );
        /** for input move down operation**/

        childInstance1.instance.subscriptions.add(
          editWrapperInstance.instance.onMoveDown.subscribe(() => {
            const index = childInstance1.instance.schema.components.indexOf(childInstance.instance.schema);
            childInstance1.instance.array_move(childInstance1.instance.schema.components, index, index + 1);
            childInstance1.instance.rebuild();
          }),
        );
      }
    });
  }
}
