import { Component, OnInit } from '@angular/core';
import { Role } from 'models-lib';
import { Window, WindowService } from 'window-lib';
import { FundDocumentAccessConfig } from '../../models/fundDocumentAccessConfig';
import { OPERATION_DETAILS_CONFIG } from '../../role-access-management.config';
import { OperationAccessDetailsComponent } from '../operation-access-details/operation-access-details.component';

@Component({
  selector: 'app-document-rbacconfig',
  templateUrl: './document-rbacconfig.component.html',
  styleUrls: ['./document-rbacconfig.component.css'],
})
export class DocumentRBACConfigComponent extends Window implements OnInit {
  documentRBACroles: Role[] = [];
  fundDocumentAccessConfig: FundDocumentAccessConfig;
  allOtherCategory: any = {
    active: true,
    authorizedRoles: [],
    authorizedUsers: null,
    blackListUsers: [],
    folders: [],
    id: null,
    name: '',
    whiteListUsers: [],
  };
  constructor(private windowService: WindowService) {
    super();
  }

  ngOnInit() {
    this.documentRBACroles = this.data.fundDocumentAccessConfig.relatedRoles;
    this.documentRBACroles.forEach((role) => {
      role.hasCategory = [];
    });
    this.allOtherCategory.authorizedRoles = this.data.fundDocumentAccessConfig.authRoles;
    this.allOtherCategory.whiteListUsers = this.data.fundDocumentAccessConfig.whiteList;
    this.allOtherCategory.blackListUsers = this.data.fundDocumentAccessConfig.blackList;
    this.fundDocumentAccessConfig = this.data.fundDocumentAccessConfig;
    this.fundDocumentAccessConfig.categories.push(this.allOtherCategory);
    if (this.fundDocumentAccessConfig.categories.length == 0) {
      this.allOtherCategory.name = 'All Documents Categories';
    } else {
      this.allOtherCategory.name = 'All Others';
    }
    this.fundDocumentAccessConfig.categories.forEach((cat) => {
      cat.authorizedRoles.forEach((element) => {
        if (this.documentRBACroles.find((el) => el.id == element.id)) {
          this.documentRBACroles.find((el) => el.id == element.id).hasCategory[
            this.fundDocumentAccessConfig.categories.indexOf(cat)
          ] = true;
        }
      });
    });
  }

  viewCategoryDetails(header) {
    let data = { displayMode: true, operation: header, roles: this.documentRBACroles };
    this.windowService
      .openWindowDeprecated(OperationAccessDetailsComponent, data, OPERATION_DETAILS_CONFIG)
      .then((window) => {
        window.onDataChange.subscribe((res) => {});
      });
  }
}
