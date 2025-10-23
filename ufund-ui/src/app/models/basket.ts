import { Need } from "./needs";

/**
 * Represents the user's shopping cart as returned by the backend.
 * Each cart contains a list of Need items (with name, cost, quantity, etc.).
 */
export interface ShoppingCart {
  /** Items currently in the shopping cart.
   *  Serialized from the server’s `getItemsInShoppingCart()` method.
   */
  itemsInShoppingCart: Need[];
}

/**
 * Utility for constructing a minimal Need payload suitable for adding to a cart.
 *
 * @param name - Name of the Need to add.
 * @param qty - Quantity to set; defaults to 1.
 * @returns A partial Need object containing only name and quantity.
 *
 * Example:
 * ```ts
 * const item = needPayload('laptop', 2);
 * // => { name: 'laptop', currentQuantity: 2 }
 * ```
 */
export function needPayload(name: string, qty: number = 1): Partial<Need> {
  return {
    name,
    currentQuantity: qty
  };
}

/**
 * Compute the total number of items in the cart.
 * Safely handles null/undefined carts.
 *
 * @param cart - The cart object (optional).
 * @returns The total count of all `currentQuantity` values across cart items.
 *
 * Example:
 * ```ts
 * const count = cartItemCount(cart); // e.g., 5
 * ```
 */
export function cartItemCount(cart?: ShoppingCart): number {
  if (!cart) return 0;
  return (
    cart.itemsInShoppingCart?.reduce(
      (acc, n) => acc + (n.currentQuantity ?? 0),
      0
    ) ?? 0
  );
}

/**
 * Compute the total cost of all items in the cart.
 * Multiplies each item’s `cost` by its `currentQuantity`.
 * Gracefully handles missing or zero values.
 *
 * @param cart - The cart object (optional).
 * @returns The numeric total cost (0 if empty or undefined).
 *
 * Example:
 * ```ts
 * const total = cartTotal(cart); // e.g., 249.99
 * ```
 */
export function cartTotal(cart?: ShoppingCart): number {
  if (!cart) return 0;
  return (
    cart.itemsInShoppingCart?.reduce(
      (acc, n) => acc + (n.cost * (n.currentQuantity ?? 0)),
      0
    ) ?? 0
  );
}
