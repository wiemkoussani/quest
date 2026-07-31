import { Component, OnInit, Output, EventEmitter, Input, Renderer2, ElementRef } from '@angular/core';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-add-shareholding-stats',
  templateUrl: './add-shareholding-stats.component.html',
  styleUrls: ['./add-shareholding-stats.component.css'],
})
export class AddShareholdingStatsComponent extends AuditComponent implements OnInit {
  @Output() valueChange = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  @Input() data;
  shareholdingStats: any;
  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.shareholdingStats = {};
  }

  ngOnInit() {
    this.shareholdingStats = this.data;
  }

  onSubmit() {
    this.dataChangeEvent.emit(this.shareholdingStats);
    this.closeEvent.emit();
    /* this.valueChange.emit(this.shareholdingStats);
    this.display= false; */
  }
  cancel() {
    this.closeEvent.emit();
  }
}
