import { UserValidationDto } from './user-validation-dto';
import { CompanyValidationDto } from './company-validation-dto';
import { ScenarioPeriod } from 'src/app/deliverables/models/scenario-period';
import { Template } from '../../deliverables/models/template';

export class TaskValidation {
  id: number;
  userValidators: UserValidationDto[];
  companyValidators: CompanyValidationDto[];
  scenarioPeriods: ScenarioPeriod[];
  templateList: Template[];
  templateSelectionStrategy: 'Manually' | 'AutoSelect' = 'Manually';
  categoryList: any[];

  constructor() {
    this.userValidators = [];
    this.companyValidators = [];
    this.scenarioPeriods = [];
    this.templateList = [];
    this.categoryList = [];
  }
}
