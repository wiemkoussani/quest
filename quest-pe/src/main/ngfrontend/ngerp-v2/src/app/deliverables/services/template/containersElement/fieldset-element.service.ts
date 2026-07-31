import { Injectable, Type } from '@angular/core';
import { FormElement, FormContainerService } from '../../../models/form-schema';
import { TextComponent } from '../../../components/templates/template-builder/elements/leafs/text/text.component';
import { YesNoComponent } from '../../../components/templates/template-builder/elements/leafs/yes-no/yes-no.component';
import { SelectionComponent } from '../../../components/templates/template-builder/elements/leafs/selection/selection.component';
import { DecimalComponent } from '../../../components/templates/template-builder/elements/leafs/decimal/decimal.component';
import { DateComponent } from '../../../components/templates/template-builder/elements/leafs/date/date.component';

@Injectable({
  providedIn: 'root',
})
export class FieldsetElementService implements FormContainerService {
  hasScroll: boolean = true;
  private _map: Map<string, Type<FormElement>> = new Map([
    ['TEXT', TextComponent],
    ['YES_NO', YesNoComponent],
    ['SELECTION', SelectionComponent],
    ['DECIMAL', DecimalComponent],
    ['DATE', DateComponent],
  ]);
  constructor() {}
  public getMap(): Map<string, Type<FormElement>> {
    return this._map;
  }
}
