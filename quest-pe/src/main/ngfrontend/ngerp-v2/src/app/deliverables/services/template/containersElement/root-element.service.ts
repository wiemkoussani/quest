import { Injectable, Type } from '@angular/core';
import { FormElement, FormContainerService } from '../../../models/form-schema';
import { FieldsetTemplateElementComponent } from '../../../components/templates/template-builder/elements/containers/fieldset-template-element/fieldset-template-element.component';

@Injectable({
  providedIn: 'root',
})
export class RootElementService implements FormContainerService {
  hasScroll: boolean = true;
  // @ts-ignore
  private _map: Map<string, Type<FormElement>> = new Map([['FIELDSET', FieldsetTemplateElementComponent]]);
  constructor() {}
  public getMap(): Map<string, Type<FormElement>> {
    return this._map;
  }
}
