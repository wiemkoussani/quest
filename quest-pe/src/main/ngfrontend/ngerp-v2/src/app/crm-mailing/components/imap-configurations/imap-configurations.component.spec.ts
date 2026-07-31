import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ImapConfigurationsComponent } from './imap-configurations.component';

describe('ImapConfigurationsComponent', () => {
  let component: ImapConfigurationsComponent;
  let fixture: ComponentFixture<ImapConfigurationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ImapConfigurationsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ImapConfigurationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
