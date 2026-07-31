import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { PrioritySectors } from 'src/app/grant-management/models/PrioritySectors';
import { PrioritySectorsService } from 'src/app/grant-management/services/priority-sectors.service';
import { GrantManagementService } from '../../../services/grant-management.service';

@Component({
  selector: 'app-priority-sectors-info',
  templateUrl: './priority-sectors-info.component.html',
  styleUrls: ['./priority-sectors-info.component.css'],
})
export class PrioritySectorsInfoComponent implements OnInit {
  @Input() grant: PrioritySectors;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  grantTypes: any[] = [];
  grantObject;
  groups: any[] = [];
  submitted: boolean = false;
  categories: any[] = [];
  subCategories: any[] = [];
  parameters: any;
  doesCalculatedAmountExceedGrantAmount = false;
  constructor(
    private prioritySectorsService: PrioritySectorsService,
    private grantManagementService: GrantManagementService,
  ) {}

  ngOnInit(): void {
    this.getPrioritySectorsById();
    this.getParameters();
  }
  getPrioritySectorsById() {
    this.prioritySectorsService.getPrioritySectorsById(this.grant.id).subscribe((data) => {
      this.grant = data;
      this.doesCalculatedAmountExceedGrantAmount =
        Math.abs(this.grant.project.grantAmount - this.grant.premiumToBeVerified) / this.grant.project.grantAmount >
        0.001;
    });
  }
  getParameters() {
    this.grantManagementService.getGrantsParameters().subscribe((data) => {
      this.categories = data.prioritySectorsGrantCategories;
      this.subCategories = data.subCategories;
    });
  }
}
