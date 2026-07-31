import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantCompanyListComponent } from './grant-company-list.component';

describe('GrantCompanyListComponent', () => {
  let component: GrantCompanyListComponent;
  let fixture: ComponentFixture<GrantCompanyListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantCompanyListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantCompanyListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
