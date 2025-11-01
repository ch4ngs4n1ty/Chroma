import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Location } from '@angular/common';
import { take } from 'rxjs/operators';

import { BundlesService } from '../../services/bundles.service';
import { NeedsService } from '../../services/needs.service';
import { AuthService } from '../../services/auth.service';
import { Bundle } from '../../models/bundle';
import { Need } from '../../models/needs';

@Component({
  selector: 'app-bundles-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './bundles-detail.component.html',
  styleUrls: ['./bundles-detail.component.css']
})
export class BundlesDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private api = inject(BundlesService);
  private needsApi = inject(NeedsService);
  private auth = inject(AuthService);
  private location = inject(Location);

  isAdmin$ = this.auth.isManager$;

  bundle: Bundle | undefined;
  allNeeds: Need[] = [];

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;

    this.api.getBundle(id).pipe(take(1)).subscribe(b => (this.bundle = b));
    this.needsApi.getNeeds().pipe(take(1)).subscribe(list => (this.allNeeds = list ?? []));
  }

  toggleNeed(n: Need): void {
    if (!this.bundle) return;
    const name = n.name;
    const has = this.bundle.needNames?.includes(name);
    this.bundle.needNames = has
      ? this.bundle.needNames.filter(x => x !== name)
      : [...(this.bundle.needNames || []), name];
  }

  save(): void {
    if (!this.bundle) return;
    this.api.updateBundle(this.bundle).pipe(take(1)).subscribe(() => this.goBack());
  }

  goBack(): void {
    this.location.back();
  }
}

