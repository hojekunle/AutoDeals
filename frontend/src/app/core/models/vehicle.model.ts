export type FuelType = 'PETROL' | 'DIESEL' | 'HYBRID' | 'ELECTRIC' | 'PLUGIN_HYBRID' | 'OTHER';
export type TransmissionType = 'MANUAL' | 'AUTOMATIC' | 'SEMI_AUTOMATIC' | 'CVT';
export type BodyType =
  | 'HATCHBACK'
  | 'SALOON'
  | 'ESTATE'
  | 'SUV'
  | 'COUPE'
  | 'CONVERTIBLE'
  | 'MPV'
  | 'PICKUP'
  | 'VAN'
  | 'OTHER';
export type ListingStatus = 'DRAFT' | 'ACTIVE' | 'SOLD' | 'REMOVED' | 'FLAGGED';

export interface VehicleListing {
  id: string;
  sellerId: string;
  sellerName: string;
  makeId: string;
  makeName: string;
  modelId: string;
  modelName: string;
  title: string;
  description: string;
  year: number;
  mileage: number;
  price: number;
  currency: string;
  fuelType: FuelType;
  transmission: TransmissionType;
  bodyType: BodyType;
  doors?: number;
  seats?: number;
  colour?: string;
  engineSize?: number;
  co2Emissions?: number;
  previousOwners?: number;
  serviceHistory?: string;
  motExpiry?: string;
  registration?: string;
  vin?: string;
  imageUrls: string[];
  latitude?: number;
  longitude?: number;
  postcode?: string;
  city?: string;
  region?: string;
  status: ListingStatus;
  viewCount: number;
  featured: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface SearchFilters {
  make?: string;
  model?: string;
  minPrice?: number | null;
  maxPrice?: number | null;
  minYear?: number | null;
  maxYear?: number | null;
  fuelType?: FuelType | '';
  transmission?: TransmissionType | '';
  bodyType?: BodyType | '';
  colour?: string;
  minMileage?: number | null;
  maxMileage?: number | null;
  doors?: number | null;
  seats?: number | null;
  postcode?: string;
  radiusMiles?: number | null;
  keywords?: string;
  sortBy?: string;
  page?: number;
  size?: number;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface ListingDraft {
  makeId: string;
  modelId: string;
  title: string;
  description: string;
  year: number;
  mileage: number;
  price: number;
  fuelType: FuelType;
  transmission: TransmissionType;
  bodyType: BodyType;
  doors?: number;
  seats?: number;
  colour?: string;
  imageUrls?: string[];
  latitude?: number;
  longitude?: number;
  postcode?: string;
  city?: string;
  region?: string;
  publish?: boolean;
}

export interface Make {
  id: string;
  name: string;
}

export interface Model {
  id: string;
  name: string;
  makeId: string;
}
