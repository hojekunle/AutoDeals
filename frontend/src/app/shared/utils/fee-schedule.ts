export const FEE_TIER1_MAX = 5000;
export const FEE_TIER2_MAX = 10000;
export const FEE_TIER1 = 0;
export const FEE_TIER2 = 300;
export const FEE_TIER3 = 400;

/** Flat service charge / escrow deposit by vehicle value (GBP). */
export function flatChargeFor(vehicleValue: number): number {
  const value = Number(vehicleValue) || 0;
  if (value < FEE_TIER1_MAX) return FEE_TIER1;
  if (value <= FEE_TIER2_MAX) return FEE_TIER2;
  return FEE_TIER3;
}

export function escrowTotals(subtotal: number) {
  const serviceCharge = flatChargeFor(subtotal);
  const deposit = flatChargeFor(subtotal);
  const remainder = Math.max(0, Math.round((subtotal - deposit) * 100) / 100);
  const amountDueNow = Math.round((deposit + serviceCharge) * 100) / 100;
  const totalWithFees = Math.round((subtotal + serviceCharge) * 100) / 100;
  return { subtotal, serviceCharge, deposit, remainder, amountDueNow, totalWithFees, tax: 0 };
}

/** Fees for a single vehicle listing price. */
export function feesForVehiclePrice(vehiclePrice: number) {
  return escrowTotals(Number(vehiclePrice) || 0);
}

export const FEE_SCHEDULE_COPY =
  'Cars under £5,000: free. Cars £5,000–£10,000: £300. Cars over £10,000: £400.';
