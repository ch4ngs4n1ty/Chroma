// Angular imports for core features and common modules
import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

//needs components
import { NeedsService } from '../needs.service';
import type { Need } from '../needs'; 
import { NeedsSearchComponent } from '../needs-search/needs-search.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [NgFor, NgIf, RouterModule, CommonModule, NeedsSearchComponent],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  needs: Need[] = [];

  constructor(private needsService: NeedsService) {}

  ngOnInit(): void {
    this.getNeeds();
  }

  getNeeds(): void {
    this.needsService.getNeeds()
      .subscribe(list => (this.needs = list.slice(0, 4))); // top 4
  }
}
