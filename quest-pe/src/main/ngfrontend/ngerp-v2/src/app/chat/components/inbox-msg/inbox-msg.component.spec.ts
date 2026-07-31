import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { InboxMsgComponent } from './inbox-msg.component';

describe('InboxMsgComponent', () => {
  let component: InboxMsgComponent;
  let fixture: ComponentFixture<InboxMsgComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InboxMsgComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InboxMsgComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
