import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { of } from 'rxjs';
import { ContentReportService } from '../../../../../core/services/content-report.service';
import { ContentReports } from './content-reports.component';

describe('ContentReports', () => {
  let component: ContentReports;
  let fixture: ComponentFixture<ContentReports>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ContentReports],
      imports: [FormsModule, RouterModule.forRoot([])],
      providers: [{
        provide: ContentReportService,
        useValue: { getAll: () => of([]) }
      }]
    }).compileComponents();

    fixture = TestBed.createComponent(ContentReports);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create and show no reports', () => {
    expect(component).toBeTruthy();
    expect(component.reports).toEqual([]);
  });
});
