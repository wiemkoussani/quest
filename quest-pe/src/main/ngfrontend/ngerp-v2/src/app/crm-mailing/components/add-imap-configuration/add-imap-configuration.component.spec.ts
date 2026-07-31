import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddImapConfigurationComponent } from './add-imap-configuration.component';

describe('AddImapConfigurationComponent', () => {
  let component: AddImapConfigurationComponent;
  let fixture: ComponentFixture<AddImapConfigurationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AddImapConfigurationComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddImapConfigurationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
