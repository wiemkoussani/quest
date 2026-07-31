import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Inject,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Conversation } from 'models-lib';
import { MessagesComponent } from '../messages/messages.component';
import { CustomSearchEntityEnum } from 'utils-lib';
import { ConversationServiceInterface } from '../../interfaces/conversation.service.interface';

@Component({
  selector: 'app-new-conversation',
  templateUrl: './new-conversation.component.html',
  styleUrls: ['./new-conversation.component.css'],
})
export class NewConversationComponent implements OnInit {
  @Input() isGroup: boolean;
  @ViewChild('Container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;

  selectedMembers = [];
  selectedMember: any;
  currentMember: any;
  displayAddBox = true;
  conversation: Conversation = new Conversation();
  submitted = false;
  isGroupConversation: boolean;
  invalidName: boolean = false;
  searchableEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER, CustomSearchEntityEnum.COMPANY];
  translationData: any;
  @Output() conversationModified = new EventEmitter<string>();

  constructor(
    @Inject('ConversationService') protected conversationService: ConversationServiceInterface,
    private componentFactoryResolver: ComponentFactoryResolver,
    @Inject('TranslateService') private translate: any,
  ) {
    this.translate.get('CHAT').subscribe((res) => {
      this.translationData = res;
    });
  }

  ngOnInit(): void {
    this.isGroupConversation = this.isGroup;
    this.getCurrentMember();
  }

  getCurrentMember() {
    this.conversationService.getCurrentMember().subscribe((currentMember) => {
      this.currentMember = currentMember;
    });
  }

  saveConversation() {
    this.submitted = true;
    if (!this.validSave()) return;
    if (this.conversation.name != undefined) {
      const regex = /^ *$/;
      const trimmedContent = this.conversation.name.trim();
      if (regex.test(trimmedContent)) {
        this.invalidName = true;
        return;
      }
    }
    this.selectedMembers.push(this.currentMember);
    this.conversation.members = this.selectedMembers;
    if (this.conversation.members.length == 2) {
      this.selectedMembers.forEach((member) => {
        if (member.id != this.currentMember.id) {
          this.conversation.name = member.name;
        }
      });
      if (this.conversation.name == null) this.conversation.name = this.currentMember.name;
    }
    this.conversation.group = this.conversation.members.length > 2;
    this.conversationService.saveConversation(this.conversation, this.currentMember.id).subscribe((res) => {
      this.displayAddBox = false;
      const profileFactory = this.componentFactoryResolver.resolveComponentFactory(MessagesComponent);
      const messagesComponent: ComponentRef<MessagesComponent> = profileFactory.create(this.container.parentInjector);
      res.currentUserAdmin = true;
      messagesComponent.instance.conversation = res;
      messagesComponent.instance.height = '400px';
      messagesComponent.instance.selectedMember = res.members.length == 1 ? res.members[0] : this.selectedMember;
      messagesComponent.instance.isGroup = this.conversation.members.length > 2;
      messagesComponent.instance.conversationModified.subscribe(() => this.conversationModified.emit());
      this.container.insert(messagesComponent.hostView);
    });
  }

  setGroupName() {
    this.conversationService.selectedMembers = this.selectedMembers;
    this.isGroupConversation = this.selectedMembers.length > 1;
  }

  validSave(): boolean {
    if (this.isGroup === undefined || this.conversation.name === undefined) {
      return !(
        ((this.conversation.name === undefined || this.conversation.name === '') && this.isGroupConversation) ||
        this.selectedMembers.length == 0
      );
    }
    return !(
      ((this.conversation.name === undefined || this.conversation.name === '') &&
        this.isGroupConversation &&
        this.isGroup) ||
      this.selectedMembers.length == 0
    );
  }
}
