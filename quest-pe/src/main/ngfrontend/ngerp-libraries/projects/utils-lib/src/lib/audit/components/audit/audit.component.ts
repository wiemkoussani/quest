import { AfterViewInit, Component, Inject } from '@angular/core';
import { isNil } from 'lodash';
import { SharedAuditServiceInterface } from '../../interfaces/shared-audit.service.interface';
import { Window } from 'window-lib';

@Component({
  selector: 'app-audit',
  templateUrl: './audit.component.html',
  styleUrls: ['./audit.component.css'],
})
export class AuditComponent extends Window implements AfterViewInit {
  constructor(@Inject('SharedAuditService') private sharedService: SharedAuditServiceInterface) {
    super();
  }
  ngAfterViewInit(): void {
    setTimeout(() => {
      let utils;
      if (this.data != null && this.data.readOnly == true) {
        var field = this.data.field;
        this.sharedService.setEntityField(field);
        if (this.sharedService.isParent(field) == true) {
          utils = this.sharedService.getParententityState();
          this[this.sharedService.getEntityField()] = utils.entity;
          if (!isNil(utils.fns)) this.sharedService.setCalledFn(utils.fns);
          /*console.log("is a parent component!!!",field," :  ",this[this.sharedService.getEntityField()]);
        console.log(this.sharedService.getParententityState());*/
        } else {
          utils = this.sharedService.getChildEntityState(field);
          this[this.sharedService.getEntityField()] = utils.entity;
          if (!isNil(utils.fns)) this.sharedService.setCalledFn(utils.fns);
          // console.log("is a child component",field," :  ",this[this.sharedService.getEntityField()]);
        }
        this.sharedService.getCalledFn().map((fn) => {
          //console.log(fn);
          if (!isNil(fn.parameters)) {
            try {
              this[fn.name](this[fn.parameters]);
            } catch (error) {
              //console.log(error)
            }
          } else {
            try {
              this[fn.name]();
            } catch (error) {
              //console.log(error)
            }
          }
        });
      }
    }, 0);
    setTimeout(() => {
      if (this.data != null && this.data.readOnly != null && this.data.readOnly == true) {
        this.sharedService.makeReadOnly(this['renderer'], this['elementRef']);
      } else if (this.data?.isReadOnlyAccessRights) {
        this.sharedService.makeReadOnly(this['renderer'], this['elementRef'], this.data.field);
      }
    }, 0);
  }
}
