import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RegionalDevelopmentGrantInfoComponent } from './regional-development-grant-info.component';

describe('RegionalDevelopmentGrantInfoComponent', () => {
  let component: RegionalDevelopmentGrantInfoComponent;
  let fixture: ComponentFixture<RegionalDevelopmentGrantInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RegionalDevelopmentGrantInfoComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(RegionalDevelopmentGrantInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
