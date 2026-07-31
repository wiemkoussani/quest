import { Location } from '@angular/common';
import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { noop } from 'jquery';
import { UserService } from 'src/app/shared/services/user.service';

@Component({
  selector: 'app-active-investor',
  templateUrl: './active-investor.component.html',
  styleUrls: ['./active-investor.component.css'],
})
export class ActiveInvestorComponent implements OnInit {
  @Input() data;
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  relatedInvestors: any[] = [];
  activeInvestor: any;
  filteredInvestors: any[] = [];
  investors: any = [];
  selectedIndex: number;

  constructor(
    private userService: UserService,
    private router: Router,
    private route: ActivatedRoute,
    private location: Location,
  ) {}

  ngOnInit() {
    this.getInvestors();
    //this.getActiveInvestor();
  }

  async getInvestors() {
    await this.userService
      .getRelatedInvestor()
      .toPromise()
      .then((res) => {
        res.map((investor) => {
          investor.selected = false;
          this.investors.push(investor);
        });

        this.relatedInvestors = res;
        this.getActiveInvestor();
      });
  }

  async getActiveInvestor() {
    await this.userService.getActiveInvestor().subscribe((res) => {
      console.log('active investor', res);
      this.activeInvestor = this.investors.filter((inv) => inv.id === res.id)[0];
      if (this.activeInvestor != undefined) {
        this.activeInvestor.selected = true;
        this.selectedIndex = this.investors.findIndex((inv) => inv.id === this.activeInvestor.id);
      }
    });
  }

  searchInvestor(event) {
    let aux: any[] = [];
    this.relatedInvestors
      .filter((inv) => inv.shortName.toLowerCase().includes(event.query.toLowerCase()))
      .map((investor) => {
        aux.push(investor);
      });
    this.filteredInvestors = [...aux];
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 500;
    options.height = 200;
    return options;
  }

  selectInvestor(investor, index) {
    if (this.selectedIndex != undefined) {
      this.investors[this.selectedIndex].selected = false;
    }

    this.investors[index].selected = true;
    this.selectedIndex = index;
    this.activeInvestor = investor;
  }

  apply() {
    if (this.activeInvestor)
      this.userService.saveActiveInvestor(this.activeInvestor).subscribe(
        (res) => {
          this.data ? window.location.reload() : this.redirect();
        },
        (error) => {
          if (error.status == 400) {
          }
        },
      );
  }
  redirect() {
    this.router.navigate(['home']);
  }
}
