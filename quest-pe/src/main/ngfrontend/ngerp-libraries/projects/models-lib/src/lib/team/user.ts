export class User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  backOffice: boolean;
  fullName: string;
  position: any;
  image: any;

  convertUserListDTO(entity): User {
    let user: User = new User();
    user.id = entity.id;
    user.email = entity.email;
    user.firstName = entity.firstName;
    user.lastName = entity.lastName;
    user.fullName = `${entity.firstName} ${entity.lastName}`;
    user.backOffice = entity.backOffice;
    user.position = entity.position;
    return user;
  }

  convertUserWithImageListDTO(entity): User {
    let user: User = new User();
    user.id = entity.id;
    user.email = entity.email;
    user.firstName = entity.firstName;
    user.lastName = entity.lastName;
    user.fullName = `${entity.firstName} ${entity.lastName}`;
    user.backOffice = entity.backOffice;
    user.position = entity.position;
    user.image = entity.image;
    return user;
  }
  constructor() {}
}
