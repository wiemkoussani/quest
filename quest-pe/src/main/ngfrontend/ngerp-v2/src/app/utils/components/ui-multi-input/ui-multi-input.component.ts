import { Component, OnInit, Input, NgModule } from '@angular/core';
import { InputTextModule } from 'primeng/inputtext';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-ui-multi-input',
  templateUrl: './ui-multi-input.component.html',
  styleUrls: ['./ui-multi-input.component.css'],
})
export class UiMultiInputComponent implements OnInit {
  @Input() value = [];
  @Input() forValidation;
  @Input() newTextPlaceHolder;
  newText: string;
  cache: string;
  constructor() {}
  ngOnInit() {
    this.newText = '';
  }
  updateCache(val, index) {
    this.cache = val;
    if (val == '') this.delete(index);
  }
  updateValue(index) {
    this.value[index] = this.cache;
  }
  add(val) {
    if (val != '') {
      this.value.push(val);
      this.newText = '';
    }
  }
  delete(index) {
    this.value.splice(index, 1);
  }
}
@NgModule({
  declarations: [UiMultiInputComponent],
  imports: [CommonModule, FormsModule, InputTextModule, ButtonModule],
  exports: [UiMultiInputComponent],
})
export class UiMultiInputModule {}
