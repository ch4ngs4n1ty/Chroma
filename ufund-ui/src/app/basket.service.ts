import { Injectable } from '@angular/core';

/**
 * Represents a single item in the funding basket.
 * Each item stores the ID of a need and the quantity the user wishes to fund.
 */
export interface BasketItem {
  needId: string;
  quantity: number;
}

/**
 * BasketService provides a lightweight, client-side “shopping cart” 
 * for helper users. It stores and retrieves the basket from localStorage,
 * allowing the user’s funding basket to persist across page reloads.
 */
@Injectable({ providedIn: 'root' })
export class BasketService {
  /** The localStorage key under which the basket is saved. */
  private key = 'basket';

  /**
   * Reads the basket contents from localStorage.
   * Returns an empty array if no data is found or parsing fails.
   */
  private read(): BasketItem[] {
    try {
      return JSON.parse(localStorage.getItem(this.key) || '[]');
    } catch {
      return [];
    }
  }

  /**
   * Writes the provided basket items to localStorage.
   * Silently fails if localStorage is unavailable (e.g., in SSR).
   *
   * @param items The array of BasketItem objects to save.
   */
  private write(items: BasketItem[]) {
    try {
      localStorage.setItem(this.key, JSON.stringify(items));
    } catch {}
  }

  /**
   * Returns all items currently stored in the basket.
   *
   * @returns Array of BasketItem objects.
   */
  getAll(): BasketItem[] {
    return this.read();
  }

  /**
   * Adds a need to the basket. If the need already exists, its quantity is incremented.
   *
   * @param needId The ID of the need being added.
   */
  add(needId: string): void {
    const items = this.read();
    const i = items.find(x => x.needId === needId);
    if (i) i.quantity += 1;
    else items.push({ needId, quantity: 1 });
    this.write(items);
  }

  /**
   * Removes a need from the basket entirely.
   *
   * @param needId The ID of the need to remove.
   */
  remove(needId: string): void {
    this.write(this.read().filter(x => x.needId !== needId));
  }

  /**
   * Clears all items from the basket.
   */
  clear(): void {
    this.write([]);
  }
}
