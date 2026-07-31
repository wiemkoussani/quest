import { Injectable, Type } from '@angular/core';
import { FormElement } from '../../models/form-schema';
@Injectable({
  providedIn: 'root',
})
export class MetricTagService {
  private _map: Map<string, string> = new Map([
    ['TEXT', 'fas fa-align-center'],
    ['YES_NO', 'fas fa-thumbs-up'],
    ['SELECTION', 'fas fa-caret-square-down'],
    ['DECIMAL', 'fas fa-square-root-alt'],
    ['DATE', 'fas fa-calendar-alt'],
  ]);
  constructor() {}
  public getIconByType(type: string): string {
    return this._map.get(type);
  }
}
