import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FinanlcialDirectionCheckProgressComponent } from './finanlcial-direction-check-progress.component';

describe('FinanlcialDirectionCheckProgressComponent', () => {
  let component: FinanlcialDirectionCheckProgressComponent;
  let fixture: ComponentFixture<FinanlcialDirectionCheckProgressComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [FinanlcialDirectionCheckProgressComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FinanlcialDirectionCheckProgressComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
