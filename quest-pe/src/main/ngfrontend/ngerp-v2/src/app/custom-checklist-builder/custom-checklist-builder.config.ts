import { ChecklistItemComponent } from './components/builder/components/checklist-item/checklist-item.component';
import { FroalaTextareaComponent } from './components/builder/components/froala-textarea/froala-textarea.component';
import { DropdownComponent } from './components/builder/components/dropdown/dropdown.component';
import { DateComponent } from './components/builder/components/date/date.component';
import { InputTextComponent } from './components/builder/components/input-text/input-text.component';
import { MultiTextInputComponent } from './components/builder/components/multi-text-input/multi-text-input.component';
import { UploadFileInputComponent } from './components/builder/components/upload-file-input/upload-file-input.component';

export const COMPONENTS_PANEL = [
  {
    icon: 'pi pi-check-circle',
    label: 'Checklist Item',
    type: 'ChecklistItem',
    class: ChecklistItemComponent,
  },
  {
    icon: 'pi pi-plus-circle',
    label: 'Froala Textarea',
    type: 'FroalaTextarea',
    class: FroalaTextareaComponent,
  },
  {
    icon: 'pi pi-chevron-circle-down',
    label: 'Dropdown',
    type: 'Dropdown',
    class: DropdownComponent,
  },
  {
    icon: 'pi pi-calendar',
    label: 'Date',
    type: 'Date',
    class: DateComponent,
  },
  {
    icon: 'pi pi-align-center',
    label: 'Text Input',
    type: 'InputTextComponent',
    class: InputTextComponent,
  },
  {
    icon: 'pi pi-list',
    label: 'List Input',
    type: 'MultiInputTextComponent',
    class: MultiTextInputComponent,
  },
  {
    icon: 'pi pi-cloud-upload',
    label: 'Upload File',
    type: 'UploadFileInputComponent',
    class: UploadFileInputComponent,
  },
];
