import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';

@Component({
  selector: 'app-predominant-sector-selection',
  templateUrl: './predominant-sector-selection.component.html',
  styleUrls: ['./predominant-sector-selection.component.css'],
})
export class PredominantSectorSelectionComponent implements OnInit {
  @Input() data: any;
  sectors: any[];
  selectedSectorId: number;
  tempSelectedOptionSector: number;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  constructor() {}

  ngOnInit(): void {
    this.sectors = this.data.sectors;
    this.selectedSectorId = this.data.selectedSectorId;
    this.tempSelectedOptionSector = this.selectedSectorId;
  }

  handleRadioClick() {
    if (this.selectedSectorId === this.tempSelectedOptionSector) {
      this.selectedSectorId = null;
      this.tempSelectedOptionSector = null;
    } else {
      this.selectedSectorId = this.tempSelectedOptionSector;
    }
  }

  submit() {
    this.dataChangeEvent.emit({ selectedSectorId: this.selectedSectorId });
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
