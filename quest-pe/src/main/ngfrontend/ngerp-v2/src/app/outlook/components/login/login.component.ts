import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { UsersService } from '../../../user-management/services/users.services';
import { LoginService } from '../../services/login.service';
import { ContactService } from '../../../crm-contact/services/contact.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
})
export class LoginComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  public email: string;
  public password: string;
  domain: string;
  constructor(
    private userService: UsersService,
    private loginService: LoginService,
    private globalMessageService: GlobalMessageService,
    private contactService: ContactService,
  ) {}

  ngOnInit(): void {
    this.userService.getUser().subscribe((data) => {
      this.email = this.data != null && this.data.senderEmail != null ? this.data.senderEmail : data.email;
    });
  }
  send() {
    this.loginService.loginEmailSender(this.email, this.password, this.data.domain.domain).subscribe((data) => {
      if (data) {
        this.loginService.getAIUserSender(this.email).subscribe((result) => {
          this.data.contactEmail.sender = result;
          this.contactService.sendEmail(this.data.contactEmail).subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Email had been sent successfully',
            );
            this.dataChangeEvent.emit(res);
            this.closeEvent.emit();
          });
        });
      } else
        this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Error, 'Wrong Credentials');
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
}
