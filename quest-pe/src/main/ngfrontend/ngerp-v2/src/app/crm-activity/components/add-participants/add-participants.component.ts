import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { SafeUrl } from '@angular/platform-browser';
import { WindowDisplayConfiguration } from 'models-lib';
import { AutoComplete } from 'primeng/autocomplete';
import { Observable } from 'rxjs';
import { shareReplay } from 'rxjs/operators';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { ImgUtilsService } from 'utils-lib';

@Component({
  selector: 'app-add-participants',
  templateUrl: './add-participants.component.html',
  styleUrls: ['./add-participants.component.css']
})
export class AddParticipantsComponent implements OnInit {
  @Input() data: any;
  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;


  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  windowDisplayConfig: WindowDisplayConfiguration;
  participantsEmailExists =false;
  activity:any;
  cache: Map<number, SafeUrl> = new Map<number, SafeUrl>();
  profilePictureObservables = new Map<number, Observable<SafeUrl>>();

  isExternalParticipant = false;

  constructor(public searchService: SearchService, private imgUtilsService: ImgUtilsService,private permissionService: PermissionService,) {
    this.windowDisplayConfig = new WindowDisplayConfiguration();
   }

  ngOnInit(): void {
    this.activity = this.data.activity;
    this.isExternalParticipant = this.data.isExternalParticipant;
  }
  checkParticipantsEmails() {
    for (let participant of this.activity.externalParticipants) {
      if (participant.mainMail) {
        this.participantsEmailExists = true;
        return;
      }
    }
    for (let participant of this.activity.internalParticipants) {
      if (participant.email) {
        this.participantsEmailExists = true;
        return;
      }
    }
    this.participantsEmailExists = false;
    this.activity.sendInvitation = false;
  }

  unselectExternalParticipant(event) {
    if (event.id == this.data.data.contact.id) {
      let tbl: any[] = [];
      let relatedTo = this.data.data.contact;
      relatedTo.type = 'CONTACT';
      tbl.push(relatedTo);
      this.activity.externalParticipants.map((entry) => {
        tbl.push(entry);
      });
      this.activity.externalParticipants = [];
      this.activity.externalParticipants = [...tbl];
      // this.checkParticipantsEmails(this.activity);
    }
  }

  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }

  getContactProfilePicture(imageId: number): Observable<SafeUrl> {
    if (this.profilePictureObservables.has(imageId)) {
      return this.profilePictureObservables.get(imageId);
    }
    const observable = this.imgUtilsService.loadImageAndCache(imageId, this.cache).pipe(
      shareReplay(1), 
    );
    this.profilePictureObservables.set(imageId, observable);
    return observable;
  }


  cancel() {
    this.closeEvent.emit();
  }
  add(){
    let data ={activity:this.activity,participantsEmailExists:this.participantsEmailExists}
    this.dataChangeEvent.emit(data);
    this.closeEvent.emit();
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
}
