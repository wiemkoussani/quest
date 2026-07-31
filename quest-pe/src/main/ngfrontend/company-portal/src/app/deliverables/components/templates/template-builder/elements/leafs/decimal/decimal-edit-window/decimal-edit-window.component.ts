import { Component, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import { FormElementEditWindow, FormElementSchema } from '../../../../../../../models/form-schema';
import { SelectItem } from 'primeng/api';
import { FormBuilderService } from '../../../../../../../services/form-builder.service';
import { RootElementService } from '../../../../../../../services/template/containersElement/root-element.service';
import { filter } from 'rxjs/operators';
import { isNil } from 'lodash';

@Component({
  selector: 'app-decimal-edit-window',
  templateUrl: './decimal-edit-window.component.html',
  styleUrls: ['./decimal-edit-window.component.css'],
})
export class DecimalEditWindowComponent implements OnInit, FormElementEditWindow {
  data: { schema: FormElementSchema };
  @Output() closeEvent: EventEmitter<void> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<FormElementSchema> = new EventEmitter();
  unitNatureList: SelectItem[] = [
    { label: 'Currency', value: 'currency' },
    { label: 'Other Unit', value: 'unit' },
  ];
  suggestionUnitList: any[] = [];
  decimalParameters: { currencies: any[]; units: any[] } = { currencies: [], units: [] };
  filteredUnitListSuggestions: SelectItem[] = [];
  isSaveBtnClicked: boolean = false;
  @ViewChild('editWindowDecimal', { static: true }) editWindowDecimal: any;
  constructor(private formBuilderService: FormBuilderService) {}

  ngOnInit() {
    this.formBuilderService
      .extractDecimalParameters()
      .asObservable()
      .pipe(filter((parameters) => !isNil(parameters)))
      .subscribe((parameters) => {
        this.decimalParameters = parameters;
        this.refreshSuggestions();
      });
    this.editWindowDecimal.control.markAsUntouched();
    this.editWindowDecimal.control.markAsPristine();
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.isSaveBtnClicked = true;
    if (this.editWindowDecimal.form.valid) {
      this.dataChangeEvent.emit(this.data.schema);
      this.closeEvent.emit();
    }
  }
  handleHasUnitButtonChange($event: any) {
    $event
      ? (this.data.schema.properties.unit = { nature: 'currency', isMutable: false, value: null })
      : (this.data.schema.properties.unit = null);
    this.refreshSuggestions();
  }
  search($event: any) {
    let aux: any[] = [];
    this.suggestionUnitList
      .filter((type) => type.value.toLowerCase().includes($event.query))
      .map((typ) => {
        aux.push(typ);
      });
    this.filteredUnitListSuggestions = [...aux];
  }
  refreshSuggestions() {
    if (this.data.schema.properties.unit != null) {
      this.data.schema.properties.unit.nature == 'currency'
        ? (this.suggestionUnitList = this.decimalParameters.currencies.map((currency) => {
            return { id: currency.id, value: currency.name };
          }))
        : (this.suggestionUnitList = this.decimalParameters.units.map((unit) => {
            return { id: unit.id, value: unit.value };
          }));
      this.editWindowDecimal.control.markAsUntouched();
      this.editWindowDecimal.control.markAsPristine();
    }
  }
}
