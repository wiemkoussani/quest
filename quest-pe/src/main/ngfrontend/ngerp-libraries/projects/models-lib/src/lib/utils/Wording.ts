export class Wording {
  public english: string;
  public french: string;

  constructor(obj: { english: string; french: string }) {
    this.english = obj.english;
    this.french = obj.french;
  }

  public toJson(): any {
    return {
      english: this.english,
      french: this.french,
    };
  }
}
