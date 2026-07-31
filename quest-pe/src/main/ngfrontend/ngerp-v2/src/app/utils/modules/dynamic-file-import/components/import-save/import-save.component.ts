import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { DynamicImportData } from '../../models/dynamicImportData';
import { SaveData } from '../../models/saveData';

@Component({
  selector: 'app-import-save',
  templateUrl: './import-save.component.html',
  styleUrls: ['./import-save.component.css'],
})
export class ImportSaveComponent implements OnInit {
  @Input() data: DynamicImportData;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  saveData: SaveData = SaveData.saveAndContinue;
  taskName: string;

  constructor() {}

  ngOnInit(): void {
    this.taskName = this.data.taskName;
  }

  save() {
    this.dataChangeEvent.emit({ taskName: this.taskName, saveData: this.saveData });
    this.closeEvent.emit();
  }
}
