import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessCatalogComponent } from './process-catalog.component';

describe('ProcessCatalogComponent', () => {
  let component: ProcessCatalogComponent;
  let fixture: ComponentFixture<ProcessCatalogComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessCatalogComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessCatalogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
