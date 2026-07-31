import { Component, EventEmitter, Inject, OnInit, Output } from '@angular/core';
import { EventAPIProvider } from 'models-lib';
import { ApiConfigServiceInterface } from '../../interfaces/api-config-service.interface';
import { ExternalCalendarsServiceInterface } from '../../interfaces/external-calendars-service.interface';

@Component({
  selector: 'lib-google-drive-import',
  templateUrl: './google-drive-import.component.html',
  styleUrls: ['./google-drive-import.component.css'],
})
export class GoogleDriveImportComponent implements OnInit {
  items = [
    {
      tooltipOptions: {
        tooltipLabel: 'Grid',
      },
      icon: 'pi pi-th-large',
      command: () => {
        this.isGridView = true;
      },
    },
    {
      tooltipOptions: {
        tooltipLabel: 'List',
      },
      icon: 'pi pi-bars',
      command: () => {
        this.isGridView = false;
      },
    },
    {
      tooltipOptions: {
        tooltipLabel: 'Select All',
      },
      icon: 'pi pi-check-circle',
      command: () => {
        this.selectAllFiles();
      },
    },
    {
      tooltipOptions: {
        tooltipLabel: 'Unselect All',
      },
      icon: 'pi pi-times-circle',
      command: () => {
        this.clearSelection();
      },
    },
  ];
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  onlineMeetingTools: any[] = [
    {
      label: 'Google meet',
      value: EventAPIProvider.GOOGLE,
      img: 'assets/img/third_party_logos/google_logo.png',
    },
    {
      label: 'Teams',
      value: EventAPIProvider.MICROSOFT,
      img: 'assets/img/third_party_logos/teams_logo.png',
    },
  ];
  configurationsOptions: any[] = [];
  files: any[] = [];

  driveConfiguration: any = null;
  googleAuthUrl: string | null = null;

  imgPath: string;
  driveAPIProvider: EventAPIProvider = EventAPIProvider.GOOGLE;
  selectedFiles: string[] = [];
  isGridView: boolean = false;
  isLoading: boolean = false;

  constructor(
    @Inject('ApiConfigurationStepsService') protected apiConfigService: ApiConfigServiceInterface,
    @Inject('ExternalCalendanrsService') protected externalCaldendarsService: ExternalCalendarsServiceInterface,
  ) {}

  ngOnInit(): void {
    this.initializeImgPath();
    this.getRelatedProviderConfigurations();
  }

  getRelatedProviderConfigurations() {
    this.externalCaldendarsService.getConfigurationsListPerProvider(this.driveAPIProvider).subscribe((res) => {
      this.configurationsOptions = res;
      if (this.configurationsOptions.length == 1) {
        this.driveConfiguration = this.configurationsOptions[0];
        if (this.driveConfiguration.provider == 'GOOGLE') {
          this.authorizeGoogleCalendar();
        }
      }
    });
  }
  chooseCalendarConfiguration(event) {
    this.driveConfiguration = event.value;
    if (this.driveConfiguration.provider == 'MICROSOFT') {
      this.getDocumentsOptionsPerConfiguration();
    } else if (this.driveConfiguration.provider == 'GOOGLE') {
      this.authorizeGoogleCalendar();
    }
  }
  authorizeGoogleCalendar() {
    this.apiConfigService.authorizeGoogleDrive(this.driveConfiguration).subscribe({
      next: (res) => {
        this.googleAuthUrl = res.httpLink;
        const authWindow = this.openGoogleAuthWindow(this.googleAuthUrl);

        const checkWindowClosed = setInterval(() => {
          if (authWindow.closed) {
            clearInterval(checkWindowClosed);
            this.getDocumentsOptionsPerConfiguration();
          }
        }, 1000);
      },
      error: (err) => {},
    });
  }
  openGoogleAuthWindow(url: string) {
    return window.open(url, '_blank', 'width=600,height=400');
  }
  getDocumentsOptionsPerConfiguration() {
    this.isLoading = true;
    this.apiConfigService.getDocumentsOptionsPerConfiguration(this.driveConfiguration, this.driveAPIProvider).subscribe(
      (docs) => {
        this.files = [...docs];
        this.isLoading = false;
      },
      (error) => {
        this.files = [];
      },
    );
  }
  initializeImgPath() {
    const matchingProvider = this.onlineMeetingTools.find((tool) => tool.value === this.driveAPIProvider);
    this.imgPath = matchingProvider ? matchingProvider.img : null;
  }

  toggleView() {
    this.isGridView = !this.isGridView;
  }

  toggleSelection(fileId: string) {
    if (this.selectedFiles.includes(fileId)) {
      this.selectedFiles = this.selectedFiles.filter((id) => id !== fileId);
    } else {
      this.selectedFiles.push(fileId);
    }
  }

  isSelected(fileId: string): boolean {
    return this.selectedFiles.includes(fileId);
  }

  selectAllFiles() {
    this.selectedFiles = this.files.map((file) => file.id);
  }

  clearSelection() {
    this.selectedFiles = [];
  }

  save() {
    this.apiConfigService.downloadDocumentsFromDrive(this.selectedFiles).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }
  isVisibleFileContainer() {
    return this.files.length > 0;
  }
  onImageError(event: Event) {
    const imgElement = event.target as HTMLImageElement;
    imgElement.src = 'assets/img/googleDrive/google-docs.png';
  }
}
