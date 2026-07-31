import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { PresenceFormAddComponent } from './presence-form-add.component';

describe('PresenceFormAddComponent', () => {
  let component: PresenceFormAddComponent;
  let fixture: ComponentFixture<PresenceFormAddComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [PresenceFormAddComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PresenceFormAddComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
