import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';

@Component({
  selector: 'app-multi-text',
  templateUrl: './multi-text.component.html',
  styleUrls: ['./multi-text.component.css'],
})
export class MultiTextComponent implements OnInit {
  constructor() {}
  ngOnInit(): void {}

  @Input()
  textList: string[];
  @Output()
  textListChange = new EventEmitter<string[]>();

  newText: string = '';

  cache: string;

  addText(val) {
    if (val != '') {
      this.textList.push(val);
      this.newText = '';
      this.textListChange.emit(this.textList);
    }
  }
  delete(index) {
    this.textList.splice(index, 1);
    this.textListChange.emit(this.textList);
  }

  updateCache(val, index) {
    this.cache = val;
    if (val == '') this.delete(index);
  }

  updateValue(index) {
    this.textList[index] = this.cache;
    this.textListChange.emit(this.textList);
  }
}
