import { Component, Input, OnInit } from '@angular/core';
import { Project } from '../../models/Project';
import { ProjectService } from '../../services/project.service';

@Component({
  selector: 'app-project-details',
  templateUrl: './project-details.component.html',
  styleUrls: ['./project-details.component.css'],
})
export class ProjectDetailsComponent implements OnInit {
  @Input() project: Project;

  governorates: any[] = [];
  delegations: any[] = [];
  sectors: any[] = [];
  activities: any[] = [];
  natureOfInvestments: any[] = [];

  constructor(private projectService: ProjectService) {}

  ngOnInit(): void {
    this.getProjectParameters();
  }

  getProjectParameters() {
    this.projectService.getProjectParameters().subscribe((res) => {
      this.governorates = res['governorates'];
      this.sectors = res['sectors'];
      this.activities = res['activities'];
      this.natureOfInvestments = res['natureOfInvestments'];
      this.getDelegationFromSelectedGovernorate();
    });
  }

  getDelegationFromSelectedGovernorate() {
    console.log(this.delegations);
    if (this.project.governorate) {
      const selectedGovernorate = this.governorates.find(
        (governorate) => governorate.name === this.project.governorate.name,
      );
      if (selectedGovernorate) {
        this.delegations = selectedGovernorate.delegations;
      }
    } else {
      this.delegations = [];
    }
  }
}
