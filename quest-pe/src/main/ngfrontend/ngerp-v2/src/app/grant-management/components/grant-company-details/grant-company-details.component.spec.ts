import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantCompanyDetailsComponent } from './grant-company-details.component';

describe('GrantCompanyDetailsComponent', () => {
  let component: GrantCompanyDetailsComponent;
  let fixture: ComponentFixture<GrantCompanyDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantCompanyDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantCompanyDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
