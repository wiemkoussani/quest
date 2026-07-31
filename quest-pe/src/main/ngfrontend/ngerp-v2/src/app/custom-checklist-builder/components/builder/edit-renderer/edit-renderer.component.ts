import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  Input,
  OnDestroy,
  OnInit,
  Type,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { EditWrapperComponent } from '../edit-wrapper/edit-wrapper.component';
import { ContainerService } from '../../../services/container.service';
import { ItemService } from '../../../services/item.service';
import { Subscription } from 'rxjs';
import { ChecklistInstance } from '../../../models/ChecklistInstance';
import { ParametersService } from 'src/app/parameters/services/parameters.service';
import { isNil } from 'lodash';
import { OverviewFieldsUtilService } from 'utils-lib';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-edit-renderer',
  templateUrl: './edit-renderer.component.html',
  styleUrls: ['./edit-renderer.component.css'],
})
export class EditRendererComponent implements OnInit, OnDestroy {
  @ViewChild('childrenViewContainerRef', { read: ViewContainerRef, static: true }) childrenViewContainerRef;
  @Input() form: ChecklistInstance = new ChecklistInstance(); // = {title: '', components: []};
  private subscriptions = new Subscription();

  constructor(
    private resolver: ComponentFactoryResolver,
    private containerService: ContainerService,
    private itemService: ItemService,
    private parametersService: ParametersService,
    private overviewFieldsUtilService: OverviewFieldsUtilService,
    private featureToggleService: FeatureToggleService,
  ) {}
  ngOnInit() {
    this.parametersService.getAllOverViewFields(null).subscribe((res) => {
      this.parametersService.overviewFields = this.filterOverviewFields(res.overviewFieldsDtos);
      this.subscriptions.add(
        this.containerService.$selectedContainer.subscribe((item) => {
          if (!item.isSubContainer) {
            const containerType = this.containerService.fetchClass(item);
            const containerInstance = this.append(containerType, this.childrenViewContainerRef);
            this.form.components.push(containerInstance.instance.schema);
          }
        }),
      );
      if (this.form != undefined && this.form.definition != undefined)
        this.form.components = JSON.parse(this.form.definition).components;
      this.build(this.form);
    });
  }
  append(componentType: Type<any>, containerRef) {
    const componentFactory = this.resolver.resolveComponentFactory(componentType);
    const editWrapperFactory = this.resolver.resolveComponentFactory(EditWrapperComponent);
    const editWrapperInstance = containerRef.createComponent(editWrapperFactory);
    const componentInstance = componentFactory.create(editWrapperInstance.injector);
    editWrapperInstance.instance.componentRef = componentInstance;

    this.subscriptions.add(
      editWrapperInstance.instance.close.subscribe(() => {
        editWrapperInstance.destroy();
        const index = this.form.components.indexOf(componentInstance.instance.schema);
        this.form.components.splice(index, 1);
      }),
    );
    this.subscriptions.add(
      editWrapperInstance.instance.onMoveUp.subscribe(() => {
        const index = this.form.components.indexOf(componentInstance.instance.schema);
        this.array_move(this.form.components, index, index - 1);
        this.rebuild(this.form);
      }),
    );
    this.subscriptions.add(
      editWrapperInstance.instance.onMoveDown.subscribe(() => {
        const index = this.form.components.indexOf(componentInstance.instance.schema);
        this.array_move(this.form.components, index, index + 1);
        this.rebuild(this.form);
      }),
    );
    return componentInstance;
  }

  filterOverviewFields(overviewFields: any[]): any[] {
    return overviewFields.filter((overviewField) => {
      if (!isNil(overviewField.mandatoryFieldsEnum)) {
        let fieldInfos = this.overviewFieldsUtilService.getOverviewFieldInformationByKey(
          overviewField.mandatoryFieldsEnum,
        );
        overviewField.visibilityKey = fieldInfos?.visibilityKey;
        overviewField.relatedFieldSetEnum = this.overviewFieldsUtilService.getRelatedFieldSetByKey(
          overviewField.mandatoryFieldsEnum,
        );
        return (
          overviewField.mandatoryFieldsEnum.includes('DYNAMIC') ||
          overviewField.mandatoryFieldsEnum.includes('Custom') ||
          (this.featureToggleService.isVisible(overviewField.visibilityKey) &&
            overviewField.relatedFieldSetEnum != null)
        );
      }
      return false;
    });
  }

  rebuild(form) {
    this.childrenViewContainerRef.clear();
    this.subscriptions.unsubscribe();
    this.subscriptions = new Subscription();
    this.build(form);
  }

  build(form) {
    /** this method used for parent Sections (or containers) and their inputs**/
    form.components.forEach((c, index) => {
      const containerType =
        this.containerService.fetchClass(
          c,
        ); /** containerService is dedicated for sections and subsections  rendering **/
      const containerInstance = this.append(containerType, this.childrenViewContainerRef);
      containerInstance.instance.schema = c;

      this.form.components[index].components.forEach((child) => {
        if (child.type != 'AccordionComponent') {
          /** rendering Sections inputs **/
          const childType = this.itemService.fetchClass(child); /** itemService is dedicated for inputs rendering **/
          if (childType != null) {
            // @ts-ignores
            const childFactory = this.resolver.resolveComponentFactory(childType);
            const editWrapperFactory = this.resolver.resolveComponentFactory(EditWrapperComponent);
            const editWrapperInstance =
              containerInstance.instance.childrenViewContainerRef.createComponent(editWrapperFactory);
            const childInstance = childFactory.create(editWrapperInstance.injector);
            childInstance.instance.schema = child;
            editWrapperInstance.instance.componentRef = childInstance;
            /** for input delete operation**/
            containerInstance.instance.subscriptions.add(
              editWrapperInstance.instance.close.subscribe(() => {
                editWrapperInstance.destroy();
                const index = containerInstance.instance.schema.components.indexOf(childInstance.instance.schema);
                containerInstance.instance.schema.components.splice(index, 1);
              }),
            );
            /** for input move up operation**/

            containerInstance.instance.subscriptions.add(
              editWrapperInstance.instance.onMoveUp.subscribe(() => {
                const index = containerInstance.instance.schema.components.indexOf(childInstance.instance.schema);
                containerInstance.instance.array_move(containerInstance.instance.schema.components, index, index - 1);
                containerInstance.instance.rebuild();
              }),
            );
            /** for input move down  operation**/

            containerInstance.instance.subscriptions.add(
              editWrapperInstance.instance.onMoveDown.subscribe(() => {
                const index = containerInstance.instance.schema.components.indexOf(childInstance.instance.schema);
                containerInstance.instance.array_move(containerInstance.instance.schema.components, index, index + 1);
                containerInstance.instance.rebuild();
              }),
            );
          }
        }
        if (child.type == 'AccordionComponent') {
          /** it's subSection **/
          this.buildChild(child, containerInstance);
        }
      });
    });
  }

  buildChild(childForm, containerRef: ComponentRef<any>) {
    /** this method used for SubSections (or child containers) and their inputs**/

    const childType = this.containerService.fetchClass(childForm);
    // @ts-ignores
    const childFactory = this.resolver.resolveComponentFactory(childType);
    const editWrapperFactory = this.resolver.resolveComponentFactory(EditWrapperComponent);
    const editWrapperInstance = containerRef.instance.childrenViewContainerRef.createComponent(editWrapperFactory);
    const childInstance1 = childFactory.create(editWrapperInstance.injector);
    childInstance1.instance.schema = childForm;
    editWrapperInstance.instance.componentRef = childInstance1;
    /** for subSection delete operation**/
    this.subscriptions.add(
      editWrapperInstance.instance.close.subscribe(() => {
        editWrapperInstance.destroy();
        const index = containerRef.instance.schema.components.indexOf(childInstance1.instance.schema);
        containerRef.instance.schema.components.splice(index, 1);
      }),
    );
    /** for subSection move up operation**/

    this.subscriptions.add(
      editWrapperInstance.instance.onMoveUp.subscribe(() => {
        const index = containerRef.instance.schema.components.indexOf(childInstance1.instance.schema);
        this.array_move(containerRef.instance.schema.components, index, index - 1);
        containerRef.instance.rebuild();
      }),
    );
    /** for subSection move down  operation**/
    this.subscriptions.add(
      editWrapperInstance.instance.onMoveDown.subscribe(() => {
        const index = containerRef.instance.schema.components.indexOf(childInstance1.instance.schema);
        this.array_move(containerRef.instance.schema.components, index, index + 1);
        containerRef.instance.rebuild();
      }),
    );
    childForm.components.forEach((child) => {
      if (child.type == 'AccordionComponent') {
        this.buildChild(child, childInstance1); /** recursive **/
      }
    });
    childInstance1.instance.rebuild();
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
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
  swapArrayElements = function (arr, indexA, indexB) {
    var temp = arr[indexA];
    arr[indexA] = arr[indexB];
    arr[indexB] = temp;
  };
}
