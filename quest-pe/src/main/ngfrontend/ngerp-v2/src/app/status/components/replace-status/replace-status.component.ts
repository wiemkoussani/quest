import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { Status } from 'models-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-replace-status',
  templateUrl: './replace-status.component.html',
  styleUrls: ['./replace-status.component.css'],
})
export class ReplaceStatusComponent extends AuditComponent implements OnInit {
  constructor(sharedService: SharedAuditService, private renderer: Renderer2, private elementRef: ElementRef) {
    super(sharedService);
  }
 
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter<string>();
  @Output() closeEvent = new EventEmitter();

  statusLabel: string = null;
  statusOptions: string[];

  ngOnInit() {
    this.statusOptions = this.data.statusOptions;
  }

  save() {
    this.dataChangeEvent.emit(this.statusLabel);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
