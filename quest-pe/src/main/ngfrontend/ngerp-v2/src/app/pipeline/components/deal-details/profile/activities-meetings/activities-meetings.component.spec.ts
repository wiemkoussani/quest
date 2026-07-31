import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ActivitiesMeetingsComponent } from './activities-meetings.component';

describe('ActivitiesMeetingsComponent', () => {
  let component: ActivitiesMeetingsComponent;
  let fixture: ComponentFixture<ActivitiesMeetingsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ActivitiesMeetingsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ActivitiesMeetingsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
