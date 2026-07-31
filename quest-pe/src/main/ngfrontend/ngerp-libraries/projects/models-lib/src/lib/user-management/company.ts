export class Company {
  id: number;
  firstName: String;
  lastName: String;
  userName: String;
  company: string;
  email: String;
  login: String;
  name: string;
  imageDto: any;
  type: any;

  constructor() {}

  convertComapny(entity): Company {
    let company: Company = new Company();
    company.id = entity.id;
    company.firstName = entity.firstName;
    company.name = `${entity.firstName} ${entity.lastName}`;
    company.lastName = entity.lastName;
    company.company = entity.company.name;
    company.email = entity.email;
    company.login = entity.login;
    company.imageDto = entity.imageDto;
    company.type = entity.company.type;
    return company;
  }
}
