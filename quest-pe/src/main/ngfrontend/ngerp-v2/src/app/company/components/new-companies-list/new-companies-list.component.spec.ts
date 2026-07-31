import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NewCompaniesListComponent } from './new-companies-list.component';

describe('NewCompaniesListComponent', () => {
  let component: NewCompaniesListComponent;
  let fixture: ComponentFixture<NewCompaniesListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [NewCompaniesListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(NewCompaniesListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
