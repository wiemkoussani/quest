import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { SustainableDevelopment } from 'src/app/grant-management/models/SustainableDevelopment';
import { SustainableDevelopmentService } from 'src/app/grant-management/services/sustainable-development.service';
import { GrantManagementService } from '../../../services/grant-management.service';

@Component({
  selector: 'app-sustainable-development-info',
  templateUrl: './sustainable-development-info.component.html',
  styleUrls: ['./sustainable-development-info.component.css'],
})
export class SustainableDevelopmentInfoComponent implements OnInit {
  @Input() grant: SustainableDevelopment;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  submitted: boolean = false;
  categories: any[];
  types: any[];
  sustainableDevelopmentGrantCategories: any[];
  doesCalculatedAmountExceedGrantAmount: any = false;
  constructor(
    private sustainableDevelopmentService: SustainableDevelopmentService,
    private grantManagementService: GrantManagementService,
  ) {}

  ngOnInit(): void {
    this.getSustainableDevelopmentById();
    this.getParameters();
  }
  getSustainableDevelopmentById() {
    this.sustainableDevelopmentService.getSustainableDevelopmentById(this.grant.id).subscribe((data) => {
      this.grant = data;
    });
    this.doesCalculatedAmountExceedGrantAmount =
      Math.abs(this.grant.project.grantAmount - this.grant.premiumToBeVerified) / this.grant.project.grantAmount >
      0.001;
  }
  getParameters() {
    this.grantManagementService.getGrantsParameters().subscribe((data) => {
      this.categories = data.sustainableDevelopmentGrantCategories;
    });
  }
}
