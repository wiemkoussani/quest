import { Component, Input, OnInit } from '@angular/core';
import { ComplianceAlert } from 'src/app/compliance-alert/models/compliance-alert';
import { ComplianceEntity } from 'models-lib';
import { RuleService } from 'src/app/custom-rule/services/rule.service';
import { UploadService } from 'src/app/utils/services/upload.service';
import { SearchableEntityEnum } from 'utils-lib';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-alert-monitoring-target',
  templateUrl: './alert-monitoring-target.component.html',
  styleUrls: ['./alert-monitoring-target.component.css'],
})
export class AlertMonitoringTargetComponent implements OnInit {
  constructor(private ruleService: RuleService, private uploadService: UploadService) {}
  @Input() alert: ComplianceAlert;
  @Input() scope: ComplianceEntity;
  @Input() data;
  suggestions: any[];
  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  autocompleteEntries: { [key: string]: any } = {};
  ngOnInit(): void {}
  validateData(): boolean {
    return true;
  }
  search(searchTerm) {
    this.ruleService.getEntities(searchTerm, this.scope.classPath).subscribe(
      (res) => (this.suggestions = this.groupResults([...res])),
      (error) => console.log(error),
    );
  }
  removeDuplicate(event: any) {
    if (this.alert.monitoringTargets.filter((target) => target.id === event.id).length > 1) {
      this.alert.monitoringTargets.pop();
    }
  }
  getDescriptionContact(id: any) {
    var description = '';
    const details = this.autocompleteEntries[id]?.extraDetails;

    if (details?.jobTitle) {
      if (description != '') description += '\t\u2022\t';
      description += details.jobTitle;
    }

    if (details?.employedBy) {
      if (description != '') description += '\t\u2022\t';
      description += details.employedBy;
    }
    return description;
  }
  getDescriptionCompany(id: any) {
    let description = '';
    const details = this.autocompleteEntries[id].extraDetails;
    const type = this.autocompleteEntries[id].category;
    if (type) {
      description += type;
    }
    if (details?.companySector) {
      description += `\t \u2022 \t${details.companySector}`;
    }
    return description;
  }

  getDescriptionUser(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;

    var description = '';
    if (details?.email) {
      description = details.email;
    }
    return description;
  }
  getDescriptionFund(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;
    var description = '';

    if (details?.fundType) {
      if (description != '') description += '\t \u2022 \t';
      description += details.fundType;
    }
    if (details?.fundStatus) {
      if (description != '') description += '\t \u2022 \t';
      description += details.fundStatus;
    }
    if (details?.currency) {
      if (description != '') description += '\t \u2022 \t';
      description += details.currency;
    }

    return description;
  }
  getDescriptionInvestor(id: any) {
    let description = '';
    const subType = this.autocompleteEntries[id].subType;

    if (subType == 'VEHICLE') {
      description += subType;
    }
    return description;
  }
  processAutoCompleteEntry(entry: any) {
    const { type, extraDetails, id } = entry;
    if (this.autocompleteEntries.hasOwnProperty(id)) {
      return;
    }
    this.autocompleteEntries[id] = entry;
    this.loadImages(id, extraDetails, type);
  }
  loadImages(id: any, data: any, type: any) {
    if (type === 'COMPANY') {
      this.getImage(id, data?.companyLogo);
    } else if (type === 'CONTACT') {
      this.getImage(id, data?.profilePicture || data?.businessCard);
    } else if (type === 'USER') {
      this.getImage(id, data?.image);
    }
  }
  getImageFromService(id: any, imgId: number) {
    if (imgId && id) {
      this.uploadService.downloadFile(imgId).subscribe(
        (data) => {
          this.createImageFromBlob(id, data);
        },
        (error) => {
          console.log(error);
        },
      );
    }
  }

  createImageFromBlob(id: string, image: Blob) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        this.imageEntry[id] = reader.result;
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  getImage(id: any, logoId: any) {
    if (logoId) this.getImageFromService(id, logoId);
  }
  groupResults(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    const groups = {
      [SearchableEntityEnum.USER]: { label: SearchableEntityEnum.USER, items: [] },
      [SearchableEntityEnum.CONTACT]: { label: SearchableEntityEnum.CONTACT, items: [] },
      [SearchableEntityEnum.INVESTOR]: { label: SearchableEntityEnum.INVESTOR, items: [] },
      [SearchableEntityEnum.FUND]: { label: SearchableEntityEnum.FUND, items: [] },
      [SearchableEntityEnum.COMPANY]: { label: SearchableEntityEnum.COMPANY, items: [] },
      [SearchableEntityEnum.TAG]: { label: SearchableEntityEnum.TAG, items: [] },
    };

    for (let entity of serchResults) {
      if (entity.type) {
        switch (entity.type) {
          case 'USER':
            groups[SearchableEntityEnum.USER].items.push(entity);
            break;
          case 'CONTACT':
            groups[SearchableEntityEnum.CONTACT].items.push(entity);
            break;
          case 'INVESTOR':
            groups[SearchableEntityEnum.INVESTOR].items.push(entity);
            break;
          case 'FUND':
            groups[SearchableEntityEnum.FUND].items.push(entity);
            break;
          case 'COMPANY':
            groups[SearchableEntityEnum.COMPANY].items.push(entity);
            break;
          case 'TAG':
            groups[SearchableEntityEnum.TAG].items.push(entity);
            break;
          // Add default case if needed
        }
      }
    }
    for (const groupKey in groups) {
      if (groups[groupKey].items.length > 0) {
        selectedItemGroups.push(groups[groupKey]);
      }
    }
    return selectedItemGroups;
  }
}
