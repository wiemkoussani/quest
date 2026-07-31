import { Component, OnInit, Input } from '@angular/core';
import { InputTextModule } from 'primeng/inputtext';

@Component({
  selector: 'app-ui-multi-input',
  templateUrl: './ui-multi-input.component.html',
  styleUrls: ['./ui-multi-input.component.css'],
})
export class UiMultiInputComponent implements OnInit {
  @Input() value = [];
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
