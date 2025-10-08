import { Component } from '@angular/core';
import { NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Location } from '@angular/common';

import { NeedsService } from '../needs.service';
import type { Need } from '../needs';

/**
 * NeedsDetailComponent
 * ---------------------
 * Displays details for a single Need object.
 * Allows editing and saving changes, as well as navigating back.
 */
@Component({
  selector: 'app-needs-detail',
  standalone: true,
  imports: [FormsModule, NgIf, UpperCasePipe, RouterModule, CommonModule],
  templateUrl: './needs-detail.component.html',
  styleUrls: ['./needs-detail.component.css']
})
export class NeedsDetailComponent {
  need: Need | undefined; // holds the currently selected Need

  constructor(
    private route: ActivatedRoute, // grabs route parameters (id)
    private needsService: NeedsService, // service for fetching/updating needs
    private location: Location // Angular Location service for navigation
  ) {}

  ngOnInit(): void {
    this.getNeed(); // load Need when component initializes
  }

  /**
   * Retrieve Need by ID from route params and set to local state.
   */
  private getNeed(): void {
    const id = this.route.snapshot.paramMap.get('id')!; // ! asserts non-null
    this.needsService.getNeed(id).subscribe(n => (this.need = n)); // async call
  }

  goBack(): void {
    this.location.back(); // navigate back in history
  }

  save(): void {
    // Only save if the Need is defined
    if (this.need) {
      // updateNeed returns Observable, subscribe to trigger and go back
      this.needsService.updateNeed(this.need).subscribe(() => this.goBack());
    }
  }
}
