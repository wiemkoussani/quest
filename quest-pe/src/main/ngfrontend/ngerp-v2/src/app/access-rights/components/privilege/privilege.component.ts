import { Component, Input, OnInit } from '@angular/core';
import { Privilege } from '../../models/privilege';
import { TranslateService } from '@ngx-translate/core';
import { AccessRightsService } from '../../services/access-rights.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-privilege',
  templateUrl: './privilege.component.html',
  styleUrls: ['./privilege.component.css'],
})
export class PrivilegeComponent extends Window implements OnInit {
  actions = ['List', 'View', 'Edit', 'Delete'];
  levels = [0, 1, 2, 3, 4];
  @Input() privilege: Privilege;
  @Input() subModuleList;
  @Input() parentsPrivilege: Privilege[] = [];
  @Input() childrenPrivilege: Privilege[] = [];
  @Input() readOnly: boolean = false;
  viewAllOrNoneIsSelected: any;
  editAllOrNoneIsSelected: any;
  translationData: any;
  featureToggleMap: Map<string, string>;
  constructor(private translateService: TranslateService, private accessRightsService: AccessRightsService) {
    super();
    this.featureToggleMap = this.accessRightsService.getFeatureToggleMap();
  }

  ngOnInit(): void {
    this.translateService.get('ACCESS_RIGHTS').subscribe((res) => {
      this.translationData = res;
    });

    if (this.privilege) {
      this.checkThisPrivilegeViewEditSets();
    }
  }

  getOptionsForRow(levelIndex: number | undefined): string[] {
    if (levelIndex !== undefined && levelIndex >= 0 && levelIndex < this.actions.length) {
      return this.actions.slice(0, levelIndex);
    }
    return this.actions;
  }

  updatePrivilegeLevel() {
    if (this.privilege.level < 3) {
      this.privilege.editSet = [];
    }

    if (this.privilege.level < 2) {
      this.privilege.viewSet = [];
    }
    this.setParentsLevel();
    this.setChildrenLevel();
  }

  setParentsLevel() {
    this.parentsPrivilege.forEach((element) => {
      if (this.privilege.level > element.level) {
        element.level = this.privilege.level;
      }
    });
    this.setParent();
    this.setChildren();
  }

  setChildrenLevel() {
    this.childrenPrivilege.forEach((element) => {
      if (this.privilege.level < element.level) {
        element.level = this.privilege.level;
      }
    });
    this.setParent();
    this.setChildren();
  }

  setViewSet() {
    this.privilege.editSet = this.privilege.editSet.filter((val) => this.privilege.viewSet.includes(val));
    this.checkThisPrivilegeViewEditSets();
    this.setParent();
    this.setChildren();
  }

  setEditSet() {
    const combinedArray = this.privilege.editSet.concat(this.privilege.viewSet);
    const uniqueArray = [...new Set(combinedArray)];
    this.privilege.viewSet = uniqueArray;
    this.checkThisPrivilegeViewEditSets();
  }

  setParent() {
    this.setParentViewSet();
    this.setParentEditSet();
  }

  setChildren() {
    this.setChildrenViewSet();
    this.setChildrenEditSet();
  }

  setParentViewSet() {
    if (!this.parentsPrivilege || !this.privilege) return;
    this.parentsPrivilege.forEach((element) => {
      const combinedArray = this.privilege.viewSet.concat(element.viewSet);
      const uniqueArray = [...new Set(combinedArray)];
      element.viewSet = uniqueArray;
    });
  }

  setChildrenViewSet() {
    if (!this.childrenPrivilege || !this.privilege) return;
    this.childrenPrivilege.forEach((element) => {
      element.viewSet = element.viewSet.filter((val) => this.privilege.viewSet.includes(val));
    });
  }

  setParentEditSet() {
    if (!this.parentsPrivilege || !this.privilege) return;
    this.parentsPrivilege.forEach((element) => {
      const combinedArray = this.privilege.editSet.concat(element.editSet);
      const uniqueArray = [...new Set(combinedArray)];
      element.editSet = uniqueArray;
    });
  }

  setChildrenEditSet() {
    if (!this.childrenPrivilege || !this.privilege) return;
    this.childrenPrivilege.forEach((element) => {
      element.editSet = element.editSet.filter((val) => this.privilege.editSet.includes(val));
    });
  }

  removeFromEditSet() {
    this.privilege.viewSet.forEach((element) => {
      this.privilege.editSet.filter((val) => {
        this.privilege.editSet.includes(element);
      });
    });
  }

  isSubModuleListEmpty(): boolean {
    return this.subModuleList.length == 0;
  }

  selectAllView() {
    this.privilege.viewSet = [...this.subModuleList];
    this.checkThisPrivilegeViewEditSets();
    this.setParent();
    this.setChildren();
  }
  selectAllEdit() {
    this.privilege.viewSet = [...this.subModuleList];
    this.privilege.editSet = [...this.subModuleList];
    this.checkThisPrivilegeViewEditSets();
    this.setParent();
    this.setChildren();
  }

  unselectAllView() {
    this.privilege.viewSet = [];
    this.privilege.editSet = [];
    this.checkThisPrivilegeViewEditSets();
    this.setParent();
    this.setChildren();
  }

  unselectAllEdit() {
    this.privilege.editSet = [];
    this.checkThisPrivilegeViewEditSets();
    this.setParent();
    this.setChildren();
  }

  checkThisPrivilegeViewEditSets() {
    this.checkAllViewSelectionOrUnselection(this.privilege.viewSet);
    this.checkAllEditSelectionOrUnselection(this.privilege.editSet);
    this.setParent();
    this.setChildren();
  }

  checkAllViewSelectionOrUnselection(set) {
    if (set.length == 0) {
      this.viewAllOrNoneIsSelected = 'none';
    } else if (set.length == this.subModuleList.length) {
      this.viewAllOrNoneIsSelected = 'all';
    } else {
      this.viewAllOrNoneIsSelected = 'notEmpty';
    }
  }

  checkAllEditSelectionOrUnselection(set) {
    if (set.length == 0) {
      this.editAllOrNoneIsSelected = 'none';
    } else if (set.length == this.subModuleList.length) {
      this.editAllOrNoneIsSelected = 'all';
    } else {
      this.editAllOrNoneIsSelected = 'notEmpty';
    }
  }

  isValidPrivilege(): boolean {
    if (this.isActivitiyModule() || this.readOnly) {
      return true;
    }
    return this.accessRightsService.isValidPrivilege(this.privilege);
  }

  isActivitiyModule(): boolean {
    return this.subModuleList.length == 0;
  }
}
