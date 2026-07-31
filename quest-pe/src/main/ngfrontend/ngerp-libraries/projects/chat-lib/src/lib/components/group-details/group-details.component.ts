import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
import { noop } from 'rxjs';
import { ConversationServiceInterface } from '../../interfaces/conversation.service.interface';
import { UploadServiceInterface } from 'utils-lib';

@Component({
  selector: 'app-group-details',
  templateUrl: './group-details.component.html',
  styleUrls: ['./group-details.component.css'],
})
export class GroupDetailsComponent implements OnInit {
  @Input() data: any;

  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  selectedGroupName = '';
  profilePics: any[] = [];
  editMode: boolean = false;
  conversation: any;
  currentMember: any;
  groupImage: string | ArrayBuffer;
  isGroupImageEdit = false;
  isGroupNameEdit = false;
  editConversation: any;
  newName = '';
  constructor(
    @Inject('ConversationService') private conversationService: ConversationServiceInterface,
    @Inject('UploadService') private uploadService: UploadServiceInterface,
  ) {}

  ngOnInit(): void {
    this.getCurrentMember();
    this.conversation = this.data.conversation;
    this.selectedGroupName = this.data.conversation.name;
    if (this.conversation.image != null) this.getImageFromService(this.conversation.image.id);
  }
  getCurrentMember() {
    this.conversationService.getCurrentMember().subscribe(async (data) => {
      this.currentMember = data;
    });
  }

  edit(canceled?: boolean) {
    this.editMode = !this.editMode;
  }

  invalidField(): boolean {
    return this.selectedGroupName.length == 0;
  }

  save() {
    this.conversation.name = this.selectedGroupName;
    this.editMode = !this.editMode;
    this.isGroupNameEdit = true;
  }

  update() {
    if (this.profilePics.length != 0) {
      this.conversation.image = this.profilePics[0];
      this.isGroupImageEdit = true;
    } else {
      noop();
    }
    this.conversationService.updateConversation(this.conversation, this.currentMember.id).subscribe((res) => {
      this.editConversation = {
        conversation: res,
        isGroupNameEdit: this.isGroupNameEdit,
        isGroupImageEdit: this.isGroupImageEdit,
      };
      this.dataChangeEvent.emit(this.editConversation);
    });
  }

  getImageFromService(imgId: number) {
    this.uploadService.downloadFile(imgId).subscribe(
      (data) => {
        this.createImageFromBlob(data);
      },
      (error) => {},
    );
  }

  createImageFromBlob(image: Blob) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        this.groupImage = reader.result;
      },
      false,
    );
    if (image) {
      reader.readAsDataURL(image);
    }
  }
}
