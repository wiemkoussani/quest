import { CustomForm } from '../custom-form/CustomForm';

export class DealOverviewsCustomFormDtos {
  customKeyFiguresForm: CustomForm = new CustomForm();
  customValuationAtEntryForm: CustomForm = new CustomForm();
  customDealInfoForm: CustomForm = new CustomForm();
  customDealOverviewsForm: CustomForm = new CustomForm();
  dynamicCustomForms: CustomForm[] = [];

  constructor() {}
}
