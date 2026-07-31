import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { ProcessArtifact } from '../../models/process-artifact';
import { EditValidatorsComponent } from '../../../workflow/components/validators/edit-validators/edit-validators.component';
import { WindowService, WindowConfigService } from 'window-lib';
import { ProcessArtifactParameters } from '../../models/process-artifact-parameters';
import { isNil, isUndefined } from 'lodash';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-process-artifacts-details',
  templateUrl: './process-artifacts-details.component.html',
  styleUrls: ['./process-artifacts-details.component.css'],
})
export class ProcessArtifactsDetailsComponent extends AuditComponent implements OnInit {
    @Output() dataChangeEvent = new EventEmitter();
    @Output() closeEvent = new EventEmitter();
    @Input() data;
  artifact: ProcessArtifact = new ProcessArtifact();
  parameters: ProcessArtifactParameters = new ProcessArtifactParameters();
  invalidForm: boolean = false;
  saveIsClicked: boolean = false;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    const isEditArtifactMode = !isUndefined(this.data.artifact);
    if (isEditArtifactMode) {
      this.artifact = this.data.artifact;
      if (isNil(this.artifact.superAdminsIncludedAsValidators)) {
        this.artifact.superAdminsIncludedAsValidators = true;
      }
    }
    this.parameters = this.data.parameters;
  }

  openAddUploaderWindow() {
    const data = {
      memberType: 'Responsible for upload',
      transitionItem: { validators: this.artifact.uploaders },
      lastTeamGroupList: this.parameters.teamGroups,
      showValidationContext: false,
      responsibleForUpload: true,
    };
    this.windowService
      .openWindowDeprecated(
        EditValidatorsComponent,
        data,
        this.windowConfigService.createConfig({ width: 550 }, 'Responsible for upload'),
      )
      .then((window) =>
        window.onDataChange.subscribe((data) => {
          this.artifact.uploaders = data;
        }),
      );
  }

  openAddValidatorWindow() {
    const data = {
      memberType: 'Validators',
      transitionItem: { validators: this.artifact.validators },
      lastTeamGroupList: this.parameters.teamGroups,
      showValidationContext: false,
      responsibleForUpload: false,
    };
    this.windowService
      .openWindowDeprecated(
        EditValidatorsComponent,
        data,
        this.windowConfigService.createConfig({ width: 550 }, 'Responsible for Validation'),
      )
      .then((window) =>
        window.onDataChange.subscribe((data) => {
          this.artifact.validators = data;
          if (this.artifact.validators.length > 0 && this.artifact.requiredValidations == 0)
            this.artifact.requiredValidations = 1;
          if (this.artifact.requiredValidations > data.length) this.artifact.requiredValidations = data.length;
        }),
      );
  }

  cancel() {
    this.closeEvent.emit();
  }

  save(validForm: boolean, uploaders: number) {
    this.saveIsClicked = true;

    if (validForm && uploaders != 0) {
      this.dataChangeEvent.emit(this.artifact);
      this.closeEvent.emit();
    } else {
      this.invalidForm = true;
    }
  }
}
