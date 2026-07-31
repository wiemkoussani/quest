export class IdentifierMap {
  public static get PARTSMAP(): any {
    let year = new Date().getFullYear();
    let years: string[] = [];
    for (let i = 0; i < 50; i++) {
      years.push(year.toString());
      year--;
    }
    return {
      0: [
        'CY',
        'FY',
        '1M',
        '2M',
        '3M',
        '4M',
        '5M',
        '6M',
        '7M',
        '8M',
        '9M',
        '10M',
        '11M',
        '12M',
        '1Q',
        '2Q',
        '3Q',
        '4Q',
        '1H',
        '2H',
        '1Y',
        ...years,
      ],
      1: [
        '1M',
        '2M',
        '3M',
        '4M',
        '5M',
        '6M',
        '7M',
        '8M',
        '9M',
        '10M',
        '11M',
        '12M',
        '1Q',
        '2Q',
        '3Q',
        '4Q',
        '1H',
        '2H',
        '1Y',
        ...years,
      ],
      2: [...years],
    };
  }
}
