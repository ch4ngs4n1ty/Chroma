import { Component } from '@angular/core';
import { NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Location } from '@angular/common';

import { NeedsService } from '../../services/needs.service';
import { AuthService } from '../../services/auth.service';
import { Observable } from 'rxjs';
import { Need } from '../../models/needs';

@Component({
  selector: 'app-needs-detail',
  standalone: true,
  imports: [FormsModule, NgIf, UpperCasePipe, RouterModule, CommonModule],
  templateUrl: './needs-detail.component.html',
  styleUrls: ['./needs-detail.component.css']
})
export class NeedsDetailComponent {
  need: Need | undefined;
  isAdmin$: Observable<boolean>;

  constructor(
    private route: ActivatedRoute,
    private needsService: NeedsService,
    private location: Location,
    auth: AuthService
  ) {
    this.isAdmin$ = auth.isManager$;
  }

  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug')!;
    this.resolveBySlug(slug);
  }

  private toSlug(name: string): string {
    return name
      .toLowerCase()
      .trim()
      .replace(/&/g, 'and')
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  /**
   * Load all needs, find the one whose slug matches the URL,
   * then fetch the full object by its canonical name (server API).
   */
  private resolveBySlug(slug: string): void {
    this.needsService.getNeeds().subscribe(list => {
      const match = (list || []).find(n => this.toSlug(n.name) === slug);
      if (!match) { this.need = undefined; return; }
      this.needsService.getNeed(match.name).subscribe(n => this.need = n || undefined);
    });
  }

  goBack(): void { this.location.back(); }

  save(): void {
    if (this.need) {
      this.needsService.updateNeed(this.need).subscribe(() => this.goBack());
    }
  }
}