import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { NeedsService } from '../needs.service';
import { ProgressService } from '../progress.service';
import type { Need } from '../needs';

@Component({
  selector: 'app-needs',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './needs.component.html',
  styleUrls: ['./needs.component.css']
})
export class NeedsComponent implements OnInit {
  needs: Need[] = [];
  selected?: Need;
  draftName = '';

  constructor(
    private needsService: NeedsService,
    private progress: ProgressService
  ) {}

  ngOnInit(): void {
    // Restore tiny UI state
    const snap = this.progress.load();
    const feat = snap?.features?.needs;
    if (feat?.draftName) this.draftName = feat.draftName;
    if (feat?.selectedId) {
      this.needsService.getNeed(feat.selectedId).subscribe(n => this.selected = n);
    }

    this.getNeeds();
  }

  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => this.needs = list);
  }

  onDraftChange(val: string) {
    this.draftName = val;
    this.progress.upsertFeature('needs', { draftName: this.draftName, selectedId: this.selected?.id });
  }

  onSelect(n: Need) {
    this.selected = n;
    this.progress.upsertFeature('needs', { draftName: this.draftName, selectedId: n.id });
  }

  add(name: string) {
    const trimmed = (name || '').trim();
    if (!trimmed) return;

    const payload: Need = { id: '', name: trimmed, type: 'hardware', cost_usd: 0, quantity: 1 };
    this.needsService.addNeed(payload).subscribe(n => {
      this.needs.push(n);
      this.draftName = '';
      this.progress.upsertFeature('needs', { draftName: '', selectedId: this.selected?.id });
    });
  }

  delete(n: Need) {
    this.needs = this.needs.filter(x => x !== n);
    this.needsService.deleteNeed(n.id).subscribe();
    if (this.selected?.id === n.id) this.selected = undefined;
    this.progress.upsertFeature('needs', { draftName: this.draftName, selectedId: this.selected?.id });
  }
}
