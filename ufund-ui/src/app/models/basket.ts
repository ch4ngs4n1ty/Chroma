import { Need } from "./needs";

export interface ShoppingCart {
  /** Server serializes from getItemsInShoppingCart() */
  itemsInShoppingCart: Need[];
}

/** Tiny helper to build a Need payload when you only know the name (and maybe qty). */
export function needPayload(name: string, qty: number = 1): Partial<Need> {
  return {
    name,
    currentQuantity: qty
  };
}

/** Client-side helpers (pure functions) */
export function cartItemCount(cart?: ShoppingCart): number {
  if (!cart) return 0;
  return cart.itemsInShoppingCart?.reduce((acc, n) => acc + (n.currentQuantity ?? 0), 0) ?? 0;
}

export function cartTotal(cart?: ShoppingCart): number {
  if (!cart) return 0;
  return cart.itemsInShoppingCart?.reduce((acc, n) => acc + (n.cost * (n.currentQuantity ?? 0)), 0) ?? 0;
}
