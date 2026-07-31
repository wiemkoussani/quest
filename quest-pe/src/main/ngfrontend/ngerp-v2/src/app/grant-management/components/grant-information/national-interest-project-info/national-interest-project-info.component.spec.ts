import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NationalInterestProjectInfoComponent } from './national-interest-project-info.component';

describe('NationalInterestProjectInfoComponent', () => {
  let component: NationalInterestProjectInfoComponent;
  let fixture: ComponentFixture<NationalInterestProjectInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [NationalInterestProjectInfoComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(NationalInterestProjectInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
