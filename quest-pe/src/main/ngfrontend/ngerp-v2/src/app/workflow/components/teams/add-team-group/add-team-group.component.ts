import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { TeamGroup } from 'models-lib';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-add-team-group',
  templateUrl: './add-team-group.component.html',
  styleUrls: ['./add-team-group.component.css'],
})
export class AddTeamGroupComponent extends AuditComponent implements OnInit {
  @ViewChild('addTeamForm', { static: true }) addTeamForm: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  data: TeamGroup = null;
  newTeam: TeamGroup = new TeamGroup();
  isSaveBtnClicked: boolean = false;

  constructor(sharedService: SharedAuditService, private renderer: Renderer2, private elementRef: ElementRef) {
    super(sharedService);
  }

  ngOnInit() {
    if (this.data != null) this.newTeam = this.data;
    this.addTeamForm.control.markAsUntouched();
    this.addTeamForm.control.markAsPristine();
  }
  close() {
    this.closeEvent.emit();
  }
  addTeam() {
    this.isSaveBtnClicked = true;
    if (this.addTeamForm.form.valid) {
      this.data == null ? this.dataChangeEvent.emit(this.newTeam) : this.dataChangeEvent.emit(this.newTeam.label);
      this.closeEvent.emit();
    }
  }
}
