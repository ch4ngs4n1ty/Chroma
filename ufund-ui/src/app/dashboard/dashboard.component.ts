import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { NeedsService } from '../needs.service';
import type { Need } from '../needs';
import { NeedsSearchComponent } from '../needs-search/needs-search.component';
import { ProgressService } from '../progress.service';
import { Location } from '@angular/common';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [NgFor, NgIf, RouterModule, CommonModule, NeedsSearchComponent],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  needs: Need[] = [];

  constructor(private needsService: NeedsService, private progress: ProgressService, private location: Location) {}

  ngOnInit(): void {
    this.getNeeds();
  }

  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => (this.needs = list.slice(0, 4)));
  }

  remember(n: Need) {
    this.progress.upsertFeature('needs', { lastFromDashboardId: n.id });
  }

  goBack(): void {
    this.location.back();
  }
}


