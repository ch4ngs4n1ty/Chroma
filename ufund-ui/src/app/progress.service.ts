import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { isPlatformBrowser } from '@angular/common';
import { filter } from 'rxjs/operators';

interface ProgressSnapshot {
  lastUrl: string;
  timestamp: number;
}

@Injectable({ providedIn: 'root' })
export class ProgressService {
  private storageKey = 'chroma.progress';
  private isBrowser: boolean;

  constructor(private router: Router, @Inject(PLATFORM_ID) platformId: Object) {
    this.isBrowser = isPlatformBrowser(platformId);

    if (this.isBrowser) {
      this.router.events
        .pipe(filter(event => event instanceof NavigationEnd))
        .subscribe((event: any) => {
          this.save({ lastUrl: event.urlAfterRedirects, timestamp: Date.now() });
        });
    }
  }

  private save(snapshot: ProgressSnapshot) {
    if (!this.isBrowser) return; // skip in SSR
    localStorage.setItem(this.storageKey, JSON.stringify(snapshot));
  }

  load(): ProgressSnapshot | null {
    if (!this.isBrowser) return null;
    const raw = localStorage.getItem(this.storageKey);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as ProgressSnapshot;
    } catch {
      return null;
    }
  }

  clear() {
    if (!this.isBrowser) return;
    localStorage.removeItem(this.storageKey);
  }
}
