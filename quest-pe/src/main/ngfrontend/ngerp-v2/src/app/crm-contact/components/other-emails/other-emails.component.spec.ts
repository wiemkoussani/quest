import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OtherEmailsComponent } from './other-emails.component';

describe('OtherEmailsComponent', () => {
  let component: OtherEmailsComponent;
  let fixture: ComponentFixture<OtherEmailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OtherEmailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OtherEmailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
