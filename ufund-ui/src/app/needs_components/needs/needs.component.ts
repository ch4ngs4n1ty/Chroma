import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { NeedsService } from '../../services/needs.service';
import { ProgressService } from '../../progress.service';
import { AuthService } from '../../services/auth.service';
import { Need } from '../../models/needs';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-needs',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, CurrencyPipe],
  templateUrl: './needs.component.html',
  styleUrls: ['./needs.component.css']
})
export class NeedsComponent implements OnInit {
  needs: Need[] = [];
  selected?: Need;
  draftName = '';
  private auth = inject(AuthService)

  isAdmin$: Observable<boolean> = this.auth.isManager$;

  constructor(
    private needsService: NeedsService,
    private progress: ProgressService,
  ) {}

  ngOnInit(): void {
    // Restore tiny UI state from ProgressService
    const snap = this.progress.load();
    const feat = snap?.features?.needs as {
      draftName?: string;
      selectedId?: string;
      searchTerm?: string;
      lastFromDashboardId?: string;
    } | undefined;

    if (feat?.draftName) this.draftName = feat.draftName;
    if (feat?.selectedId) {
      this.needsService.getNeed(feat.selectedId).subscribe(n => (this.selected = n || undefined));
    }
    this.getNeeds();
  }

  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => (this.needs = list || []));
  }

  onDraftChange(val: string) {
    this.draftName = val;
    this.progress.upsertFeature('needs', { draftName: this.draftName, selectedId: this.selected?.name });
  }

  onSelect(n: Need) {
    this.selected = n;
    this.progress.upsertFeature('needs', { draftName: this.draftName, selectedId: n.name });
  }

  add(name: string) {
    const trimmed = (name || '').trim();
    if (!trimmed) return;

    const payload: Need = {
      name: trimmed,
      type: 'hardware',
      cost: 0,
      currentQuantity: 0,
      requiredQuantity: 1
    };

    this.needsService.addNeed(payload).subscribe(n => {
      if (n) {
        this.needs.push(n);
        this.draftName = '';
        this.progress.upsertFeature('needs', { draftName: '', selectedId: this.selected?.name });
      }
    });
  }

  delete(n: Need) {
    this.needs = this.needs.filter(x => x !== n);
    this.needsService.deleteNeed(n.name).subscribe();
    if (this.selected?.name === n.name) this.selected = undefined;
    this.progress.upsertFeature('needs', { draftName: this.draftName, selectedId: this.selected?.name });
  }
}
