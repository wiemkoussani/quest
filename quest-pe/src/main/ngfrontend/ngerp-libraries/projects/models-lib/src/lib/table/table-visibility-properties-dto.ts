import { TemplateDto } from './template-dto';

export class TableVisibilityPropertiesDto {
  tableColumns: TemplateDto[];
  dynamicTableEnum?: string;
  id?: number;
  label?: string;
  mainConfig?: boolean = true;
}
