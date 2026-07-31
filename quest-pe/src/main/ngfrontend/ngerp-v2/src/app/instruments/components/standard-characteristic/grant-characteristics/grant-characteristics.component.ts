import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { GrantCharacteristics } from 'src/app/instruments/models/grant-characteristics';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-grant-characteristics',
  templateUrl: './grant-characteristics.component.html',
  styleUrls: ['./grant-characteristics.component.css'],
})
export class GrantCharacteristicsComponent extends AuditComponent implements OnInit {
  @Output() grantCharacteristicsChange = new EventEmitter<GrantCharacteristics>();
  @Input() grantCharacteristics: GrantCharacteristics;
  submitted = false;

  constructor(private sharedAuditService: SharedAuditService, public featureToggleService: FeatureToggleService) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    if (this.grantCharacteristics === null) {
      this.grantCharacteristics = new GrantCharacteristics();
    }
  }

  updateGrantCharacteristics() {
    this.grantCharacteristicsChange.emit(this.grantCharacteristics);
  }
}
