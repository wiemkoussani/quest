import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EconomicSectorsInfoComponent } from './economic-sectors-info.component';

describe('EconomicSectorsInfoComponent', () => {
  let component: EconomicSectorsInfoComponent;
  let fixture: ComponentFixture<EconomicSectorsInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EconomicSectorsInfoComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EconomicSectorsInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
