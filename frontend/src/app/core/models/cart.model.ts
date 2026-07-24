export interface CartItem {
  id: string;
  listingId: string;
  title: string;
  imageUrl?: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}

export interface Cart {
  id: string;
  buyerId: string;
  items: CartItem[];
  itemCount: number;
  subtotal: number;
  updatedAt: string;
}

export interface CartTotals {
  subtotal: number;
  serviceCharge: number;
  deposit: number;
  remainder: number;
  amountDueNow: number;
  totalWithFees: number;
  /** @deprecated use serviceCharge */
  commission: number;
  platformFee: number;
  tax: number;
  total: number;
}
