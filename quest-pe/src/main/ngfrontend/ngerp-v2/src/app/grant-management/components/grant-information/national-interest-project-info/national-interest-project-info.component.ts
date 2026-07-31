import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NationalInterestProject } from 'src/app/grant-management/models/NationalInterestProject';
import { NationalInterestProjectService } from 'src/app/grant-management/services/national-interest-project.service';
import { GrantManagementService } from '../../../services/grant-management.service';

@Component({
  selector: 'app-national-interest-project-info',
  templateUrl: './national-interest-project-info.component.html',
  styleUrls: ['./national-interest-project-info.component.css'],
})
export class NationalInterestProjectInfoComponent implements OnInit {
  @Input() grant: NationalInterestProject;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  submitted: boolean = false;
  categories: any[];
  constructor(
    private nationalInterestProjectService: NationalInterestProjectService,
    private grantManagementService: GrantManagementService,
  ) {}

  ngOnInit(): void {
    this.getNationalInterestProjectById();
    this.getParameters();
  }
  getNationalInterestProjectById() {
    this.nationalInterestProjectService.getNationalInterestProjectById(this.grant.id).subscribe((data) => {
      this.grant = data;
    });
  }
  getParameters() {
    this.grantManagementService.getGrantsParameters().subscribe((data) => {
      this.categories = data.nationalInterestProjectGrantCategories;
    });
  }
}
