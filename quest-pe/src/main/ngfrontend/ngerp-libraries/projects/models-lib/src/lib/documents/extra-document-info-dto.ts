import { AfricInvestEntityDto } from './afric-invest-entity-dto';

export class ExtraDocumentInfoDto {
  id: number;
  year: number;
  category: string;
  categoryId: number;
  africInvestEntityDto: AfricInvestEntityDto;

  constructor() {
    this.africInvestEntityDto = new AfricInvestEntityDto();
  }
}
