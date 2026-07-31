import { Inject, Injectable } from '@angular/core';
import { ADD_DOCUMENT_CONFIG, ADD_DOCUMENT_CONFIG_GED } from '../../config/add-document.config';
import { INTRO_CONFIG_DOCUMENT, WindowConfigService, WindowService } from 'window-lib';
import { UpdateFileComponent } from '../components/update-file/update-file.component';
import { isNil } from 'lodash';
import { EntityEnum, NotificationStatusEnum, DocumentLinkedToEnum } from 'models-lib';
import { globalMessageServiceInterface } from '../interfaces/global-message-service.interface';
import { AddDocumentComponent } from '../components/add-document/add-document.component';
import { MEDIUM } from '../../config/core.config';
import { ModuleLoadServiceInterface } from '../interfaces/module-load-service-interface';

@Injectable({
  providedIn: 'root',
})
export class DocumentManagementService {
  data: any;
  constructor(
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Inject('ModuleLoadServiceInterface') private moduleLoadService: ModuleLoadServiceInterface,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}

  updateFile(item: any) {
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.updateFile;
    this.windowService
      .openWindowDeprecated(
        UpdateFileComponent,
        { id: item.id, name: item.name },
        this.windowConfigService.createConfig(windowConf, `Update ${item.name}`),
      )
      .then((window) => {
        window.onDataChange.subscribe((response) => {
          if (!isNil(response.data)) {
            if (response.data.length > 0) {
              response.data.map((newDocument) => {
                this.data.documents.unshift(newDocument);
              });
              item.updatePermited = false;
              item.status = 'Refused';
            }
          }
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'response.message',
            'Success',
          );
        });
      });
  }

  editDocument(item?: Document) {
    let windowConf = { ...ADD_DOCUMENT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.editdocument;
    let title = item != null ? 'Edit Document' : 'Add Document';
    let data: any = {};
    data = { document: item, documentLinkedToEnums: [DocumentLinkedToEnum.DEAL, DocumentLinkedToEnum.ESG] };
    this.windowService
      .openWindowDeprecated(AddDocumentComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Document had been saved successfully',
            'Success',
          );
          this.updateDocuments(res, this.data.documents);
        });
      });
  }

  updateDocuments(result: any, documents: any[]) {
    let doc = documents.find((doc) => doc.id == result.id);
    if (doc != null) {
      doc.documentName = result.documentName;
      doc.year = result.year;
      doc.category = result.category;
      doc.description = result.description;
      doc.relatedTo = result.relatedTo;
      this.data.documents = [...documents];
    }
  }

  editDocumentWithSave(index) {
    let item = this.data.documents[index];
    let windowConf = { ...ADD_DOCUMENT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.editdocument;
    let title = item != null ? 'Edit Document' : 'Add Document';
    let data: any = {};
    data = { document: item, noSave: false, alwaysSave: true };

    return new Promise((resolve, reject) => {
      this.windowService
        .openWindowDeprecated(AddDocumentComponent, data, this.windowConfigService.createConfig(windowConf, title))
        .then((editWindow) => {
          editWindow.onDataChange.subscribe((res) => {
            this.data.documents[index] = res;
            resolve(res);
          });

          editWindow.onClose?.subscribe(() => {
            resolve(null);
          });
        })
        .catch(reject);
    });
  }

  editDocumentWithNoSave(index): Promise<any> {
    let item = this.data.documents[index];
    let windowConf = { ...ADD_DOCUMENT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.editdocument;
    let title = item != null ? 'Edit Document' : 'Add Document';
    let data: any = {};
    data = { document: item, noSave: true };

    return new Promise((resolve, reject) => {
      this.windowService
        .openWindowDeprecated(AddDocumentComponent, data, this.windowConfigService.createConfig(windowConf, title))
        .then((editWindow) => {
          editWindow.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Document had been saved successfully',
              'Success',
            );
            this.data.documents[index] = res;
            resolve(res);
          });

          editWindow.onClose?.subscribe(() => {
            resolve(null);
          });
        })
        .catch(reject);
    });
  }

  createEditDocumentWithNoSave(index, container) {
    let item = this.data.documents[index];
    let data: any = {};
    data = { document: item, noSave: true, isFullDetailsGedMode: true };
    this.moduleLoadService.loadModule(AddDocumentComponent).then(() => {
      container.clear();
      const addDocumentComponentFactory = this.moduleLoadService.getCfr().resolveComponentFactory(AddDocumentComponent);
      const addDocumentComponentRef = container.createComponent(addDocumentComponentFactory);
      addDocumentComponentRef.instance.data = { ...data };
    });
  }
}
