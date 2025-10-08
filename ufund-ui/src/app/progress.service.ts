import { Injectable } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';

interface ProgressSnapshot {
  lastUrl: string;
  timestamp: number;
}

@Injectable({ providedIn: 'root' })
export class ProgressService {
  private storageKey = 'chroma.progress';

  constructor(private router: Router) {
    //on route changes, save current location
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe((event: any) => {
      this.save({ lastUrl: event.urlAfterRedirects, timestamp: Date.now() });
    });
  }

  private save(snapshot: ProgressSnapshot) {
    localStorage.setItem(this.storageKey, JSON.stringify(snapshot));
  }

  load(): ProgressSnapshot | null {
    const raw = localStorage.getItem(this.storageKey);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as ProgressSnapshot;
    } catch {
      return null;
    }
  }

  clear() {
    localStorage.removeItem(this.storageKey);
  }
}
