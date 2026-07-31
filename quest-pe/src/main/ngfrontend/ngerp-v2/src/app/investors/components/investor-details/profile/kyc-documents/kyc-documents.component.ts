import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { InvestorsService } from '../../../../services/investors.service';
import { Investor, EntityAuditEnum, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { saveAs } from 'file-saver';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { isNil } from 'lodash';
import { AuditsService } from '../../../../../utils/services/audits.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { InvestorVehicle } from '../../../../models/investor-vehicle';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'kyc-documents',
  templateUrl: './kyc-documents.component.html',
  styleUrls: ['./kyc-documents.component.css'],
})
export class KycDocumentsComponent extends AuditComponent implements OnInit {
  totalRecords: number;
  id: number;
  investor: Investor = new Investor();
  investorVehicle: InvestorVehicle = new InvestorVehicle();
  displayAdd: boolean = false;
  documents: any[] = [];
  hasUpdateAccess: boolean;

  constructor(
    private sharedAuditService: SharedAuditService,
    private auditService: AuditsService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private investorsService: InvestorsService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    if (this.data.isInvestorVehicle) this.getInvestorVehicleById(this.id);
    else this.getInvestorById(this.id);
  }

  getInvestorById(id: number) {
    if (isNil(this.data.revisionId)) {
      this.investorsService.getInvestorById(id).subscribe((investor) => {
        this.investor.convertToInvestor(investor);
      });
    } else {
      this.investorsService.getInvestorByIdAtSpecificRevision(id, this.data.revisionId).subscribe((investor) => {
        this.investor = investor;
      });
    }
  }
  getInvestorVehicleById(id: number) {
    if (isNil(this.data.revisionId)) {
      this.investorsService.getVehicleById(id).subscribe((investorVehicle) => {
        this.investorVehicle.convertToInvestorVehicle(investorVehicle);
      });
    } else {
      this.investorsService
        .getInvestorVehicleByIdAtSpecificRevision(id, this.data.revisionId)
        .subscribe((investorVehicle) => {
          this.investorVehicle.convertToInvestorVehicle(investorVehicle);
        });
    }
  }

  onSubmit() {
    this.data.isInvestorVehicle
      ? (this.documents = this.investorVehicle.documents)
      : (this.documents = this.investor.documents);
    this.data.isInvestorVehicle ? this.saveInvestorVehicleKYCDocuments() : this.saveInvestorKYCDocuments();
  }

  saveInvestorKYCDocuments() {
    this.investorsService.saveKycDocuments(this.documents, this.id).subscribe(
      (documents) => {
        this.investor.documents = [...documents];
        this.documents = [...documents];
        this.totalRecords = documents.length;
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.DOCUMENT,
        );
      },
      (error1) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.DOCUMENT,
        );
      },
    );
  }
  saveInvestorVehicleKYCDocuments() {
    this.investorsService.saveVehicleKycDocuments(this.documents, this.id).subscribe(
      (documents) => {
        this.investorVehicle.documents = [...documents];
        this.documents = [...documents];
        this.totalRecords = documents.length;
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.DOCUMENT,
        );
      },
      (error1) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.DOCUMENT,
        );
      },
    );
  }
  downloadFile(docId: number, docName: string) {
    this.investorsService.downloadDocument(docId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, docName);
    });
  }

  deleteFile(docId) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this document ?')
      .subscribe(() => {
        this.investorsService.deleteDocument(docId, this.id).subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.DOCUMENT,
          );
          this.investor.documents.splice(
            this.investor.documents.indexOf(this.investor.documents.find((d) => d.id == docId)),
            1,
          );
        });
      });
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  uploadInvestorDocsFinishedEvent($event) {
    console.log('finished');
    this.processUploadedFiles(this.investor.documents);
  }

  uploadVehicleDocsFinishedEvent($event) {
    console.log('finished');
    this.processUploadedFiles(this.investorVehicle.documents);
  }

  private processUploadedFiles(files: any[]) {
    files.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
