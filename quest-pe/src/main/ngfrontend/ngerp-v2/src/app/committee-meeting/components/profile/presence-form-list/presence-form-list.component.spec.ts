import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { PresenceFormListComponent } from './presence-form-list.component';

describe('PresenceFormListComponent', () => {
  let component: PresenceFormListComponent;
  let fixture: ComponentFixture<PresenceFormListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [PresenceFormListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PresenceFormListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
