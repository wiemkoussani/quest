import { Component, Input, OnInit } from '@angular/core';
import { WindowConfigService, WindowService, Window } from 'window-lib';
import { ProcessFieldsForm } from '../../models/process-fields-form';
import { ProcessFieldsFormParameters } from '../../models/process-fields-form-parameters';
import { EditValidatorsComponent } from 'src/app/workflow/components/validators/edit-validators/edit-validators.component';

@Component({
  selector: 'app-process-fields-form-details',
  templateUrl: './process-fields-form-details.component.html',
  styleUrls: ['./process-fields-form-details.component.css'],
})
export class ProcessFieldsFormDetailsComponent extends Window implements OnInit {
  @Input() form: ProcessFieldsForm = new ProcessFieldsForm();
  invalidForm: boolean = false;
  saveIsClicked: boolean = false;
  @Input() parameters: ProcessFieldsFormParameters = new ProcessFieldsFormParameters();
  @Input() readOnly: Boolean;
  @Input() label: string;

  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {
    super();
  }

  ngOnInit(): void {
    this.form.label = this.label;
    // const isEditFormMode = !isUndefined(this.data.form);
    //  if (isEditFormMode) {
    //   this.form = this.data.form;
    //  }
    //  this.parameters = this.data.parameters;
  }

  openAddUploaderWindow() {
    const data = {
      memberType: 'Assignee',
      transitionItem: { validators: this.form.assignees },
      lastTeamGroupList: this.parameters.teamGroups,
      showValidationContext: false,
      responsibleForUpload: true,
    };
    console.log(data);
    this.windowService
      .openWindowDeprecated(
        EditValidatorsComponent,
        data,
        this.windowConfigService.createConfig({ width: 550 }, 'Asseigned To '),
      )
      .then((window) =>
        window.onDataChange.subscribe((data) => {
          this.form.assignees = data;
          console.log(data);
        }),
      );
  }

  openAddValidatorWindow() {
    const data = {
      memberType: 'Validators',
      transitionItem: { validators: this.form.validators },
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
          this.form.validators = data;
          if (this.form.validators.length > 0 && this.form.requiredValidations == 0) this.form.requiredValidations = 1;
          if (this.form.requiredValidations > data.length) this.form.requiredValidations = data.length;
        }),
      );
  }

  cancel() {
    this.closeEvent.emit();
  }

  save(validForm: boolean, uploaders: number) {
    this.saveIsClicked = true;

    if (validForm && uploaders != 0) {
      this.dataChangeEvent.emit(this.form);
      this.closeEvent.emit();
    } else {
      this.invalidForm = true;
    }
  }
}
