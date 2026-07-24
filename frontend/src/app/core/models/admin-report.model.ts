export type VehicleCategoryFilter = 'CAR' | 'TRUCK' | 'MOTORCYCLE' | '';

export interface AdminCategoryMetric {
  category: string;
  count: number;
  amount: number;
}

export interface AdminReportRow {
  listingId: string;
  title: string;
  category: string;
  bodyType: string;
  listingStatus: string;
  saleType: string;
  listPrice: number;
  depositRevenue?: number | null;
  convertedRevenue?: number | null;
  orderStatus?: string | null;
  updatedAt?: string;
}

export interface AdminSalesReport {
  totalInventory: number;
  auctionsConverted: number;
  depositSalesCount: number;
  convertedSalesCount: number;
  depositRevenue: number;
  convertedSalesRevenue: number;
  inventoryByCategory: AdminCategoryMetric[];
  revenueByCategory: AdminCategoryMetric[];
  depositRevenueOverTime: { date: string; count: number; amount?: number }[];
  convertedRevenueOverTime: { date: string; count: number; amount?: number }[];
  rows: AdminReportRow[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
