import { Component } from '@angular/core';
import { NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Location } from '@angular/common';

import { NeedsService } from '../../services/needs.service';
import type { Need } from '../../models/needs'; 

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
  need: Need | undefined;

  constructor(
    private route: ActivatedRoute,
    private needsService: NeedsService,
    private location: Location
  ) {}

  ngOnInit(): void {
    this.getNeed();
  }

  /**
   * Retrieve Need by NAME from route params and set to local state.
   */
  private getNeed(): void {
    const name = this.route.snapshot.paramMap.get('name')!; // route uses :name
    this.needsService.getNeed(name).subscribe(n => (this.need = n || undefined));
  }

  goBack(): void {
    this.location.back();
  }

  save(): void {
    if (this.need) {
      this.needsService.updateNeed(this.need).subscribe(() => this.goBack());
    }
  }
}
