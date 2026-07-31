import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { OutboxMsgComponent } from './outbox-msg.component';

describe('OutboxMsgComponent', () => {
  let component: OutboxMsgComponent;
  let fixture: ComponentFixture<OutboxMsgComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [OutboxMsgComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OutboxMsgComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
