import { UntypedFormGroup } from '@angular/forms';
import { Document } from 'models-lib';
import { Input, Output, EventEmitter, Component, OnInit } from '@angular/core';

@Component({
  selector: 'app-document-expiry-date',
  templateUrl: './document-expiry-date.component.html',
  styleUrls: ['./document-expiry-date.component.css'],
})
export class DocumentExpiryDateComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  document: Document;
  expiryDocForm: UntypedFormGroup;
  constructor() {}

  ngOnInit(): void {
    this.document = this.data.doc;
    console.log(this.document);
  }

  save() {
    this.dataChangeEvent.emit(this.document);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
