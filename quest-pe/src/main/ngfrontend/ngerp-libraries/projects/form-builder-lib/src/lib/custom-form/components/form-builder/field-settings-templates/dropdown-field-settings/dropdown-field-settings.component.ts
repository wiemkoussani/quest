import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CustomField, CustomFieldTypeEnum, CustomForm } from 'models-lib';
import { SearchableEntityEnum } from 'utils-lib';
import * as math from 'mathjs';
import { isNil } from 'lodash';

@Component({
  selector: 'app-dropdown-field-settings',
  templateUrl: './dropdown-field-settings.component.html',
  styleUrls: ['./dropdown-field-settings.component.css'],
})
export class DropdownFieldSettingsComponent implements OnInit {
  @Input() data: {
    customForm: CustomForm;
    pickedField: CustomField;
  };
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  newOption: string = '';
  frenchOptionName: string = '';
  cache: string;
  errMsg: string;
  errFormulaMsg: string;
  disabledRequiredCheckbox: boolean = false;
  hoveredRowIndex: number | null = null;
  pickedModules: SearchableEntityEnum[] = [SearchableEntityEnum.CONTACT];
  searchedModules: { value: SearchableEntityEnum }[];
  formulaExpression: string;

  constructor() {}

  ngOnInit(): void {
    if (this.data.pickedField.options === null) {
      this.data.pickedField.options = [];
    }
    if (this.data.pickedField.relatedTo) {
      this.pickedModules = this.data.pickedField.relatedTo;
    }
    this.formulaExpression = this.data.pickedField.formula;
    this.searchedModules = Object.values(SearchableEntityEnum).map((module) => ({ value: module }));
    this.disabledRequiredCheckbox =
      this.data.customForm.entityScope === 'COMPANY_PROFILE' ||
      this.data.customForm.entityScope === 'DEAL_OVERVIEW' ||
      this.data.customForm.entityScope === 'KEY_FIGURES' ||
      this.data.customForm.entityScope === 'OTHER_DEAL_INFO' ||
      this.data.customForm.entityScope === 'VALUATION_AT_ENTRY' ||
      this.data.pickedField.fieldType === 'checkbox';
  }

  save() {
    let isValidFormula = this.validateUserFormula(this.formulaExpression);
    if (this.data.pickedField.fieldType === CustomFieldTypeEnum.number && !isValidFormula.response) {
      this.errFormulaMsg = isValidFormula.message;
      return;
    }
    if (this.data.pickedField.options.length === 0 && this.requireOptions()) {
      this.errMsg = 'This field requires at least 1 option';
      return;
    }
    if (this.data.pickedField.fieldType === CustomFieldTypeEnum.number) {
      this.data.pickedField.formula = isValidFormula.formula;
      this.data.pickedField.formulaDetails = isValidFormula.newFormula;
    }
    this.data.pickedField.relatedTo = this.pickedModules;
    this.dataChangeEvent.emit(this.data);
    this.closeEvent.emit();
  }

  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }

  findChoices(searchText: string) {
    const predefinedVariables = [{ name: 'TODAY', description: 'Date du jour' }];
    let displayedSuggestions: any[];
    let fields = [];
    this.data.customForm.fieldSets.forEach((fieldset) => {
      fieldset.fields.forEach((field) => {
        let fieldDetails: any = { ...field };
        fieldDetails.fieldSetName = fieldset.fieldsetName;
        fields.push(fieldDetails);
      });
    });
    displayedSuggestions = fields
      .filter(
        (field) =>
          (field.fieldType === CustomFieldTypeEnum.date || field.fieldType === CustomFieldTypeEnum.number) &&
          field.htmlId != null &&
          field.htmlId != this.data.pickedField.htmlId,
      )
      .filter((item) => item.fieldName.toLowerCase().includes(searchText.toLowerCase()));

    predefinedVariables.forEach((staticField) => {
      if (staticField.name.toLowerCase().includes(searchText.toLowerCase())) {
        displayedSuggestions.push({
          fieldName: staticField.name,
          description: staticField.description,
          isStaticDateField: true,
        });
      }
    });

    return displayedSuggestions;
  }

  validateUserFormula(userFormula: string): {
    response: boolean;
    message?: string;
    newFormula?: string;
    formula?: string;
  } {
    if (isNil(userFormula) || userFormula.length == 0) return { response: true };

    let availableSuggestionsDetails = this.findChoices('');
    let availableSuggestions = availableSuggestionsDetails.map((field) => ({
      name: field.isStaticDateField ? `${field.fieldName}` : `${field.fieldName} [${field.fieldSetName}]`,
      htmlId: field.htmlId,
      fieldType: field.fieldType,
      isStaticDateField: field.isStaticDateField,
    }));
    availableSuggestions = availableSuggestions.sort((a, b) => b.name.length - a.name.length);

    const escapeSpecialChars = (text: string): string => {
      return text.replace(/[-\/\\^$*+?.()|[\]{}]/g, '\\$&');
    };

    let formula = userFormula;
    let newFormula = userFormula;
    let isContainNumberFieldType = false;
    let isContainDateFieldType = false;

    availableSuggestions.forEach((suggestion) => {
      const escapedSuggestion = escapeSpecialChars(suggestion.name);
      const regex = new RegExp(`${escapedSuggestion}`, 'gi');
      if (suggestion.fieldType == CustomFieldTypeEnum.number) {
        let oldFormula = formula;
        formula = formula.replace(regex, '1');
        if (oldFormula != formula) isContainNumberFieldType = true;
      }
      if (
        suggestion.fieldType == CustomFieldTypeEnum.date ||
        (suggestion.isStaticDateField && suggestion.name == 'TODAY')
      ) {
        let oldFormula = formula;
        formula = formula.replace(regex, new Date().getTime().toString());
        if (oldFormula != formula) isContainDateFieldType = true;
      }
      if (suggestion.isStaticDateField && suggestion.name == 'TODAY')
        newFormula = newFormula.replace(regex, `\${${suggestion.name}\}`);
      else newFormula = newFormula.replace(regex, `\${${suggestion.htmlId}\}`);
    });

    formula = formula
      .replace(/\s*([+\-*/])\s*/g, ' $1 ')
      .replace(/\s+/g, ' ')
      .trim();

    try {
      if (/1{2,}/.test(formula)) {
        throw new CustomError('Malformed expression');
      } else if (isContainDateFieldType && isContainNumberFieldType) {
        throw new CustomError('Combination of number field and date field is not allowed');
      } else if (!formula.replace(/\s/g, '').length) {
        throw new CustomError('Expression is empty');
      }

      console.log('Formula après: ', newFormula);

      math.evaluate(formula);

      return { response: true, newFormula, formula: userFormula };
    } catch (error) {
      if (error instanceof CustomError) {
        return { response: false, message: `Invalid formula : ${error.message}` };
      }
      return { response: false, message: `Invalid formula` };
    }
  }

  getChoiceLabel(choice: any) {
    return choice.isStaticDateField ? ` ${choice.fieldName} ` : ` ${choice.fieldName} [${choice.fieldSetName}] `;
  }
  addOption() {
    if (this.newOption != '' && this.frenchOptionName != '') {
      this.data.pickedField.options.push({
        id: null,
        optionName: this.newOption,
        order: this.data.pickedField.options.length,
        frenchOptionName: this.frenchOptionName,
      });
      this.errMsg = '';
      this.newOption = '';
      this.frenchOptionName = '';
    }
  }

  updateCache(val, index) {
    this.cache = val;
    if (val == '') this.delete(index);
  }

  updateValue(index, lang: string) {
    lang === 'en'
      ? (this.data.pickedField.options[index].optionName = this.cache)
      : (this.data.pickedField.options[index].frenchOptionName = this.cache);
  }

  delete(index) {
    const optionId = this.data.pickedField.options[index].id;
    if (optionId != null) {
      this.data.customForm.deletedOptionsIds.push(this.data.pickedField.options[index].id);
    }
    this.data.pickedField.options.splice(index, 1);
  }

  sortOption() {
    this.data.pickedField.options.sort((a, b) => {
      const nameA = a.optionName.toUpperCase();
      const nameB = b.optionName.toUpperCase();

      if (nameA < nameB) {
        return -1;
      }
      if (nameA > nameB) {
        return 1;
      }

      return 0;
    });

    this.updateOrders();
  }

  requireOptions() {
    return (
      this.data.pickedField.fieldType === 'dropdown' ||
      this.data.pickedField.fieldType === 'multi_select' ||
      this.data.pickedField.fieldType === 'radio'
    );
  }

  moveUp(index: number) {
    if (index > 0) {
      [this.data.pickedField.options[index], this.data.pickedField.options[index - 1]] = [
        this.data.pickedField.options[index - 1],
        this.data.pickedField.options[index],
      ];
      this.updateOrders();
    }
  }

  moveDown(index: number) {
    if (index < this.data.pickedField.options.length - 1) {
      [this.data.pickedField.options[index], this.data.pickedField.options[index + 1]] = [
        this.data.pickedField.options[index + 1],
        this.data.pickedField.options[index],
      ];
      this.updateOrders();
    }
  }

  updateOrders() {
    this.data.pickedField.options.forEach((option, index) => {
      option.order = index;
    });
  }

  showPositionButton(index: number) {
    this.hoveredRowIndex = index;
  }

  hidePositionButton() {
    this.hoveredRowIndex = null;
  }
}
class CustomError extends Error {
  constructor(message: string) {
    super(message);
    this.name = 'CustomError';
  }
}
