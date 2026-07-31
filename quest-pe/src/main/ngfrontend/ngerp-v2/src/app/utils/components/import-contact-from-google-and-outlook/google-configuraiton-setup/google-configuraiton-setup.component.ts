import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { MenuItem, MessageService } from 'primeng/api';
import { ApiConfigurationStepsService } from '../../../../api-configuration-steps/services/api-configuration-steps.service';
import { ConfirmationDialogService, Window } from 'window-lib';
@Component({
  selector: 'app-google-configuraiton-setup',
  templateUrl: './google-configuraiton-setup.component.html',
  styleUrls: ['./google-configuraiton-setup.component.css'],
})
export class GoogleConfiguraitonSetupComponent extends Window implements OnInit {
  activeIndex: number = 0;
  fileUploaded: boolean = false;
  fileSelected: File;
  steps: MenuItem[] = [
    {
      label: 'Create a project',
    },
    {
      label: 'Enable People API',
    },
    {
      label: 'OAuth Consent Screen',
    },
    {
      label: 'Creating credentials',
    },
    {
      label: 'Publishing',
    },
  ];
  @Output() changeEvent = new EventEmitter<void>();
  clientGoogleContact: string;
  copiedInput: string | null = null;
  constructor(
    private apiConfigurationService: ApiConfigurationStepsService,
    private confirmationDialogService: ConfirmationDialogService,
    private messageService: MessageService,
  ) {
    super();
  }
  ngOnInit(): void {
    this.apiConfigurationService.getGoogleCalendarsUrl().subscribe((res) => {
      console.log(res);
      this.clientGoogleContact = res.clientContactUrl;
    });
  }
  nextStep() {
    if (this.activeIndex < this.steps.length - 1) {
      this.activeIndex++;
    }
  }
  previousStep() {
    if (this.activeIndex > 0) {
      this.activeIndex--;
    }
  }
  closeWindow() {
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }
  onFileSelected(event) {
    this.fileSelected = event.target.files[0];
  }
  upload() {
    if (this.fileSelected) {
      this.apiConfigurationService.uploadGoogleContactCredentialsJSONFile(this.fileSelected).subscribe((res) => {
        this.fileUploaded = true;
      });
    }
  }
  activateApi() {
    if (this.fileUploaded) {
      this.apiConfigurationService.activateGoogleContactApi().subscribe((res) => {
        this.openGoogleAuthWindow(res.httpLink);
        this.emitChange();
        this.closeWindow();
      });
    }
  }
  openGoogleAuthWindow(url: string): void {
    window.open(url, '_blank', 'width=600,height=400');
  }
  emitChange() {
    this.dataChangeEvent.emit();
  }
  copyToClipboard(inputId: string): void {
    const inputElement = document.getElementById(inputId) as HTMLInputElement;
    if (inputElement) {
      inputElement.select();
      document.execCommand('copy');
      this.copiedInput = inputId;

      // Reset "Copied!" message after 2 seconds
      setTimeout(() => {
        this.copiedInput = null;
      }, 2000);
    }
  }
}
