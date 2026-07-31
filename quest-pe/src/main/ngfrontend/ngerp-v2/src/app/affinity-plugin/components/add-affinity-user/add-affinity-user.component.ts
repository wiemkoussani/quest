import { Component, OnInit, Output, EventEmitter, Input } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { AffinityUser } from '../../model/affinity-user';
import { isNil } from 'lodash';
import { AffinityService } from '../../service/affinity.service';
import { AIUserDto } from 'models-lib';

@Component({
  selector: 'app-add-affinity-user',
  templateUrl: './add-affinity-user.component.html',
  styleUrls: ['./add-affinity-user.component.css'],
})
export class AddAffinityUserComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  affinityUser: AffinityUser = new AffinityUser();
  affinityUsers: AffinityUser[] = [];
  users: AIUserDto[] = [];
  submitted: boolean = false;

  constructor(public affinityService: AffinityService, public searchService: SearchService) {}

  ngOnInit() {
    /*  if(!isNil(this.data))
       this.affinityUsers=this.data; */
  }

  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }

  save() {
    /*  if( !isNil(this.affinityUser.user))
        this.affinityService.saveAffinityUser(this.affinityUser).subscribe(
          res=>{
            console.log("rst of save=>",res);
            this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
          }
        )
    } */
    this.submitted = true;
    if (!isNil(this.users) && this.users.length > 0) {
      this.users.map((user) => {
        let affUser = new AffinityUser();
        affUser.user = user;
        this.affinityUsers.push(affUser);
      });
      this.affinityService.saveAffinityUserList(this.affinityUsers).subscribe((res) => {
        console.log('rst of save=>', res);
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
