import { Injectable } from '@angular/core';
import { Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { UsersService } from './user-management/services/users.services';

@Injectable()
export class AuthActivate  {
  roles: string[];
  bool: boolean;

  constructor(private usersService: UsersService) {}

  async canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
    let user: any = null;
    await this.usersService
      .getUser()
      .toPromise()
      .then(
        (res) => {
          user = { ...res };
        },
        (err) => {
          sessionStorage.setItem('redirectUrl', 'deal');
          sessionStorage.setItem('dealId', route.queryParams['id']);
          window.location.href = '/quest-pe/v2/auth/logout-ws';
        },
      );
    return user != null;
  }
}
