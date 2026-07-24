export type OrderStatus =
  | 'PENDING_DEPOSIT'
  | 'DEPOSIT_PAID'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'REFUNDED'
  | 'DISPUTED'
  | 'PENDING_PAYMENT'
  | 'PAID'
  | 'PROCESSING'
  | 'FULFILLING';

export interface OrderItem {
  id: string;
  listingId: string;
  titleSnapshot: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}

export interface Order {
  id: string;
  buyerId: string;
  buyerEmail: string;
  status: OrderStatus;
  subtotal: number;
  commissionAmount: number;
  platformFee: number;
  taxAmount: number;
  totalAmount: number;
  serviceCharge?: number;
  depositAmount?: number;
  remainderAmount?: number;
  amountDueNow?: number;
  stripePaymentIntentId?: string;
  clientSecret?: string;
  receiptNumber?: string;
  shippingLine1?: string;
  shippingLine2?: string;
  shippingCity?: string;
  shippingRegion?: string;
  shippingPostcode?: string;
  shippingCountry?: string;
  items: OrderItem[];
  createdAt: string;
  paidAt?: string;
  depositPaidAt?: string;
  remainderPaidAt?: string;
  handoverNotifiedAt?: string;
}

export interface CheckoutRequest {
  shippingLine1: string;
  shippingLine2?: string;
  shippingCity: string;
  shippingRegion?: string;
  shippingPostcode: string;
  shippingCountry: string;
}
