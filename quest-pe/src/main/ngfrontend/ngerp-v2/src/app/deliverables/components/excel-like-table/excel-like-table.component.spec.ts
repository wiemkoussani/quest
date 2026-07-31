import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ExcelLikeTableComponent } from './excel-like-table.component';

describe('ExcelLikeTableComponent', () => {
  let component: ExcelLikeTableComponent;
  let fixture: ComponentFixture<ExcelLikeTableComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ExcelLikeTableComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ExcelLikeTableComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
