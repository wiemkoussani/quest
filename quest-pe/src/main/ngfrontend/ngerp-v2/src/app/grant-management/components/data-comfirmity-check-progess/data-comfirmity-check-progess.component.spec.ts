import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DataComfirmityCheckProgessComponent } from './data-comfirmity-check-progess.component';

describe('DataComfirmityCheckProgessComponent', () => {
  let component: DataComfirmityCheckProgessComponent;
  let fixture: ComponentFixture<DataComfirmityCheckProgessComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DataComfirmityCheckProgessComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DataComfirmityCheckProgessComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
