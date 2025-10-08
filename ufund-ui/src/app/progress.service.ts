import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { isPlatformBrowser } from '@angular/common';
import { filter } from 'rxjs/operators';

/**
 * Centralized, SSR-safe progress persistence.
 * - Stores last visited route and small per-feature state (e.g., draft inputs, selected IDs).
 * - Uses localStorage only in the browser (safe for SSR/tests).
 * - Small, JSON-serializable data only (no PII/tokens).
 */

// Per-feature mini states you want to persist
type Features = {
  subscriptions?: {
    draftName?: string;
    selectedId?: string;
  };
  needs?: {
    draftName?: string;
    selectedId?: string;
    searchTerm?: string;         
    lastFromDashboardId?: string; 
  };
};

interface Snapshot {
  lastUrl?: string;  //last successfully navigated URL
  features?: Features; //per-feature small states
  ts?: number;  //last update time (ms)
}

@Injectable({ providedIn: 'root' })
export class ProgressService {
  private readonly key = 'chroma.progress';
  private readonly isBrowser: boolean;

  constructor(private router: Router, @Inject(PLATFORM_ID) platformId: Object) {
    // Only touch window/localStorage in the browser (not on server during SSR)
    this.isBrowser = isPlatformBrowser(platformId);

    // Auto-save last route on every successful navigation
    if(this.isBrowser) {
      this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe((e: any) => {
          this.save({ lastUrl: e.urlAfterRedirects, ts: Date.now() });
        });
    }
  }

  /**
   * Load current snapshot from storage (or null if absent/invalid).
   */
  load(): Snapshot | null {
    if(!this.isBrowser) return null;
    const raw = localStorage.getItem(this.key);
    if(!raw) return null;
    try {
      return JSON.parse(raw) as Snapshot;
    } catch {// Corrupt/old data? Start fresh.
      return null;
    }
  }

  /**
   * Save a partial snapshot (merged into the existing one).
   */
  save(patch: Partial<Snapshot>): void {
    if(!this.isBrowser) return;
    const current = this.load() || {};
    const merged: Snapshot = { ...current, ...patch, ts: Date.now() };
    localStorage.setItem(this.key, JSON.stringify(merged));
  }

  /**
   * Upsert a feature’s mini-state (merged field-wise).
   * Example: upsertFeature('subscriptions', { draftName: '...' })
   */
  upsertFeature<K extends keyof Features>(key: K, data: NonNullable<Features[K]>): void {
    if(!this.isBrowser) return;
    const current = this.load() || {};
    const features = { ...(current.features || {}) };

    // Merge old+new for this feature
    const existing = (features[key] || {}) as Record<string, unknown>;
    features[key] = { ...existing, ...data } as Features[K];

    this.save({ features });
  }

  /**
   * Convenience getter for last route (or null).
   */
  getLastRoute(): string | null {
    return this.load()?.lastUrl || null;
  }

  /**
   * Clear everything (for a "Forget my progress" toggle).
   */
  clear(): void {
    if(!this.isBrowser) return;
    localStorage.removeItem(this.key);
  }
}