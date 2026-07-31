export class TemplateRepresentationDto {
  representation: string;
  overrides: string[];
  enableOverwrite: boolean;

  constructor() {
    this.overrides = [];
  }
}
