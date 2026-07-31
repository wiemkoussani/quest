import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GoogleConfiguraitonSetupComponent } from './google-configuraiton-setup.component';

describe('GoogleConfiguraitonSetupComponent', () => {
  let component: GoogleConfiguraitonSetupComponent;
  let fixture: ComponentFixture<GoogleConfiguraitonSetupComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GoogleConfiguraitonSetupComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GoogleConfiguraitonSetupComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
