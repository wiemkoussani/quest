import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MailObjectComponent } from './mail-object.component';

describe('MailObjectComponent', () => {
  let component: MailObjectComponent;
  let fixture: ComponentFixture<MailObjectComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MailObjectComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MailObjectComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
