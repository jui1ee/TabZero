export interface User {
  id: string;
  email: string;
  displayName: string;
  profileImageUrl: string | null;
  emailVerified: boolean;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: User;
}

export interface ItemListItem {
  id: string;
  title: string;
  originalUrl: string;
  domain: string | null;
  thumbnailUrl: string | null;
  contentType: string | null;
  readingStatus: string;
  starred: boolean;
  archived: boolean;
  source: string;
  extractionStatus: string;
  savedAt: string;
}

export interface TagRef {
  id: string;
  name: string;
}

export interface CollectionRef {
  id: string;
  name: string;
}

export interface ItemDetail {
  id: string;
  title: string;
  description: string | null;
  titleOverride: string | null;
  descriptionOverride: string | null;
  personalNote: string | null;
  originalUrl: string;
  canonicalUrl: string;
  domain: string | null;
  siteName: string | null;
  thumbnailUrl: string | null;
  contentType: string | null;
  readingStatus: string;
  starred: boolean;
  archived: boolean;
  source: string;
  extractionStatus: string;
  savedAt: string;
  updatedAt: string;
  lastExtractedAt: string | null;
  tags: TagRef[];
  collections: CollectionRef[];
}

export interface SaveItemResponse {
  duplicate: boolean;
  item: ItemDetail;
}

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
}

export interface Collection {
  id: string;
  name: string;
  description: string | null;
  createdAt: string;
}

export interface ApiError {
  status: number;
  code: string;
  message: string;
  fieldErrors?: { field: string; message: string }[];
}
