import { Component, OnInit } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';
import { isNil } from 'lodash';

@Component({
  selector: 'app-upload-file-input',
  templateUrl: './upload-file-input.component.html',
  styleUrls: ['./upload-file-input.component.css'],
})
export class UploadFileInputComponent implements OnInit {
  schema = {
    input: true,
    label: 'New Upload Files Input',
    type: 'UploadFileInputComponent',
    mandatory: false,
    properties: {},
    relatedOverviewFields: [],
  };
  value: any = [];
  documentsInput: any[] = [];
  deal: any;
  showOverviewFields: boolean = false;
  forValidation: boolean;
  documentSource: any;
  relatedToEntity: any;
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}

  ngOnInit() {
    if (!isNil(this.value)) {
      this.documentsInput = this.value;
    }
  }

  onUploadDocumentFinishHandler() {
    this.processUploadedFiles(this.documentsInput);
    this.value = this.documentsInput;
  }

  private processUploadedFiles(files: any[]) {
    files.forEach((file) => {
      file.relatedTo = [];
      if (this.documentSource) {
        file.documentSource = this.documentSource;
      }
      if (this.relatedToEntity) {
        const itemsToAdd = Array.isArray(this.relatedToEntity) ? this.relatedToEntity : [this.relatedToEntity];

        itemsToAdd.forEach((item) => {
          const exists = file.relatedTo.some(
            (existingItem) => existingItem.id === item.id || JSON.stringify(existingItem) === JSON.stringify(item),
          );

          if (!exists) {
            file.relatedTo.push(item);
          }
        });
      }
    });
  }
}
