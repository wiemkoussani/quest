import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { UserService } from './shared/services/user.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css'],
})
export class AppComponent {
  title = 'app';
  hasUniqueInvestor: boolean;
  constructor(private userService: UserService, private router: Router) {
    this.checkInvestorUnicity();
  }

  checkInvestorUnicity() {
    this.userService.checkUniqueInvestor().subscribe((res) => {
      this.hasUniqueInvestor = res['hasUniqueInvestor'];
      if (this.hasUniqueInvestor || res['hasActiveInvestor']) this.router.navigate(['home']);
      else this.router.navigate(['activeInvestor']);
    });
  }
}
