import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionRequestDocumentComponent } from './mission-request-document.component';

describe('MissionRequestDocumentComponent', () => {
  let component: MissionRequestDocumentComponent;
  let fixture: ComponentFixture<MissionRequestDocumentComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionRequestDocumentComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionRequestDocumentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
