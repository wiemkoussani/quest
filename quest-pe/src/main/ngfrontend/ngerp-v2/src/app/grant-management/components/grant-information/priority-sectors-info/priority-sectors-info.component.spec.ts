import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PrioritySectorsInfoComponent } from './priority-sectors-info.component';

describe('PrioritySectorsInfoComponent', () => {
  let component: PrioritySectorsInfoComponent;
  let fixture: ComponentFixture<PrioritySectorsInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [PrioritySectorsInfoComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PrioritySectorsInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
