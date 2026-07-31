import { Component, Input, OnInit } from '@angular/core';
import { CompaniesAndUsersProfiles } from '../../models/CompaniesAndUsersProfiles';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { AfricinvestEntity, UserManagement, WindowDisplayConfiguration } from 'models-lib';
import { DeliverableTasksParameters } from '../../models/deliverable-tasks-params';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { SearchableEntityEnum } from 'utils-lib';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-task-company-selection',
  templateUrl: './task-company-selection.component.html',
  styleUrls: ['./task-company-selection.component.css'],
})
export class TaskCompanySelectionComponent implements OnInit {
  @Input() task: any;
  submitted: boolean = false;
  ListCompaniesToExclude: AfricinvestEntity[] = [];
  ListUsersToExclude: UserManagement[] = [];
  parameters: DeliverableTasksParameters = new DeliverableTasksParameters();
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  constructor(private deliverableTaskService: DeliverableTaskService, public searchService: SearchService) {}

  ngOnInit() {
    this.loadParameters();
  }

  getElementsToExclude(relatedTo: string) {
    const targetModel = relatedTo == 'Company' ? this.task.sentToCompanies : this.task.sentToUsers;
    if (targetModel.length != 0) {
      let companiesAndUsersProfiles: CompaniesAndUsersProfiles = new CompaniesAndUsersProfiles();
      companiesAndUsersProfiles[relatedTo == 'Company' ? 'companyProfileDtoList' : 'userProfileDtoList'] = targetModel;
      companiesAndUsersProfiles[relatedTo == 'Company' ? 'userProfileDtoList' : 'companyProfileDtoList'] =
        relatedTo == 'Company' ? this.task.sentToUsers : this.task.sentToCompanies;
      this.deliverableTaskService.getCompaniesAndUsersByProfile(companiesAndUsersProfiles).subscribe((res) => {
        this.ListCompaniesToExclude = res.companies;
        this.ListUsersToExclude = res.users;
      });
    }
  }

  loadParameters() {
    this.deliverableTaskService.getTasksParameters().subscribe((res) => {
      this.parameters = res;
    });
  }

  validCombination(sentToModel, includedModel): boolean {
    return (!isNil(sentToModel) && sentToModel.length != 0) || (!isNil(includedModel) && includedModel.length != 0);
  }

  clearIncludedUsers() {
    this.task.includedUsers = [];
  }
  clearIncludedCompanies() {
    this.task.includedCompanies = [];
  }
}
