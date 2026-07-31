import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { NoticeDetailsComponent } from './notice-details.component';

describe('NoticeDetailsComponent', () => {
  let component: NoticeDetailsComponent;
  let fixture: ComponentFixture<NoticeDetailsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NoticeDetailsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NoticeDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
