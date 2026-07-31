export class StaticCategory {
  id: number;
  value: string;
  subCategories: StaticSubCategory[] = [];
  dynamic: boolean = false;
}

export class StaticSubCategory {
  dynamic: boolean = false;
  value: string;
}
