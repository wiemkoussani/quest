import { Component, OnInit, ViewChild, ViewContainerRef, ComponentFactoryResolver } from '@angular/core';
import { OutboxMsgComponent } from '../outbox-msg/outbox-msg.component';
import { InboxMsgComponent } from '../inbox-msg/inbox-msg.component';

@Component({
  selector: 'app-chat-room',
  templateUrl: './chat-room.component.html',
  styleUrls: ['./chat-room.component.css'],
})
export class ChatRoomComponent implements OnInit {
  @ViewChild('OutboxMsg', { read: ViewContainerRef, static: true }) outboxMsgContainer: ViewContainerRef;
  @ViewChild('InboxMsg', { read: ViewContainerRef, static: true }) inboxMsgContainer: ViewContainerRef;

  constructor(private cfr: ComponentFactoryResolver) {}

  ngOnInit() {
    this.insertInboxMsgSection();
  }

  insertOutboxMsgSection() {
    this.outboxMsgContainer.clear();
    const outboxMsgFactory = this.cfr.resolveComponentFactory(OutboxMsgComponent);
    const outboxMsgComponent = outboxMsgFactory.create(this.outboxMsgContainer.parentInjector);
    this.outboxMsgContainer.insert(outboxMsgComponent.hostView);
  }

  insertInboxMsgSection() {
    this.inboxMsgContainer.clear();
    const inboxMsgFactory = this.cfr.resolveComponentFactory(InboxMsgComponent);
    const inboxMsgComponent = inboxMsgFactory.create(this.inboxMsgContainer.parentInjector);
    this.inboxMsgContainer.insert(inboxMsgComponent.hostView);
  }

  onTabChange(event) {
    switch (event.index) {
      case 0: {
        this.insertInboxMsgSection();
        break;
      }
      case 1: {
        this.insertOutboxMsgSection();
        break;
      }
      default: {
        break;
      }
    }
  }
}
