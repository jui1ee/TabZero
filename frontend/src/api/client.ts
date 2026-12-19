import type {
  AuthResponse,
  Collection,
  ItemDetail,
  ItemListItem,
  Page,
  SaveItemResponse,
  TagRef,
  User,
} from "./types";

// In dev VITE_API_BASE_URL is empty, so requests go to the relative "/api/v1" that the
// Vite dev server proxies. In production (frontend and backend on different domains) set
// VITE_API_BASE_URL to the backend origin, e.g. https://tabzero-api.onrender.com.
const API_ORIGIN = (import.meta.env.VITE_API_BASE_URL ?? "").replace(/\/+$/, "");
const BASE = `${API_ORIGIN}/api/v1`;

let accessToken: string | null = null;

export function setAccessToken(token: string | null): void {
  accessToken = token;
}

export class ApiError extends Error {
  status: number;
  code: string;
  fieldErrors?: { field: string; message: string }[];

  constructor(
    status: number,
    code: string,
    message: string,
    fieldErrors?: { field: string; message: string }[],
  ) {
    super(message);
    this.status = status;
    this.code = code;
    this.fieldErrors = fieldErrors;
  }
}

interface RequestOptions {
  method?: string;
  body?: unknown;
  retryOnUnauthorized?: boolean;
}

async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = "GET", body, retryOnUnauthorized = true } = options;

  const headers: Record<string, string> = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";
  if (accessToken) headers["Authorization"] = `Bearer ${accessToken}`;

  const response = await fetch(`${BASE}${path}`, {
    method,
    headers,
    credentials: "include",
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (response.status === 401 && retryOnUnauthorized && !path.startsWith("/auth/")) {
    const refreshed = await tryRefresh();
    if (refreshed) {
      return request<T>(path, { ...options, retryOnUnauthorized: false });
    }
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const err = data ?? {};
    throw new ApiError(
      response.status,
      err.code ?? "ERROR",
      err.message ?? "Request failed",
      err.fieldErrors,
    );
  }
  return data as T;
}

async function tryRefresh(): Promise<boolean> {
  try {
    const res = await fetch(`${BASE}/auth/refresh`, {
      method: "POST",
      credentials: "include",
    });
    if (!res.ok) return false;
    const auth = (await res.json()) as AuthResponse;
    accessToken = auth.accessToken;
    return true;
  } catch {
    return false;
  }
}

export interface LibraryParams {
  q?: string;
  status?: string;
  source?: string;
  type?: string;
  tag?: string;
  collectionId?: string;
  starred?: boolean;
  archived?: boolean;
  sort?: string;
  page?: number;
  size?: number;
}

function toQuery(params: LibraryParams): string {
  const sp = new URLSearchParams();
  for (const [k, v] of Object.entries(params)) {
    if (v !== undefined && v !== null && v !== "") sp.append(k, String(v));
  }
  const s = sp.toString();
  return s ? `?${s}` : "";
}

export const api = {
  // Auth
  async register(email: string, displayName: string, password: string): Promise<AuthResponse> {
    const auth = await request<AuthResponse>("/auth/register", {
      method: "POST",
      body: { email, displayName, password },
    });
    accessToken = auth.accessToken;
    return auth;
  },
  async login(email: string, password: string): Promise<AuthResponse> {
    const auth = await request<AuthResponse>("/auth/login", {
      method: "POST",
      body: { email, password },
    });
    accessToken = auth.accessToken;
    return auth;
  },
  async logout(): Promise<void> {
    await request<void>("/auth/logout", { method: "POST", retryOnUnauthorized: false });
    accessToken = null;
  },
  async me(): Promise<User> {
    return request<User>("/auth/me");
  },
  async refreshSession(): Promise<AuthResponse | null> {
    const ok = await tryRefresh();
    if (!ok) return null;
    const user = await request<User>("/auth/me");
    return { accessToken: accessToken!, tokenType: "Bearer", expiresInSeconds: 0, user };
  },

  // Items
  listItems(params: LibraryParams): Promise<Page<ItemListItem>> {
    return request<Page<ItemListItem>>(`/items${toQuery(params)}`);
  },
  search(params: LibraryParams): Promise<Page<ItemListItem>> {
    return request<Page<ItemListItem>>(`/search${toQuery(params)}`);
  },
  getItem(id: string): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${id}`);
  },
  saveItem(body: {
    url: string;
    title?: string;
    note?: string;
    tags?: string[];
    collectionId?: string;
  }): Promise<SaveItemResponse> {
    return request<SaveItemResponse>("/items", { method: "POST", body });
  },
  updateItem(
    id: string,
    body: { title?: string; description?: string; note?: string; readingStatus?: string },
  ): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${id}`, { method: "PATCH", body });
  },
  deleteItem(id: string): Promise<void> {
    return request<void>(`/items/${id}`, { method: "DELETE" });
  },
  setStar(id: string, starred: boolean): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${id}/star`, { method: starred ? "POST" : "DELETE" });
  },
  setArchive(id: string, archived: boolean): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${id}/${archived ? "archive" : "restore"}`, {
      method: "POST",
    });
  },
  retryProcessing(id: string): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${id}/retry-processing`, { method: "POST" });
  },
  addTag(itemId: string, tagId: string): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${itemId}/tags/${tagId}`, { method: "POST" });
  },
  removeTag(itemId: string, tagId: string): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${itemId}/tags/${tagId}`, { method: "DELETE" });
  },
  addToCollection(itemId: string, collectionId: string): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${itemId}/collections/${collectionId}`, { method: "POST" });
  },
  removeFromCollection(itemId: string, collectionId: string): Promise<ItemDetail> {
    return request<ItemDetail>(`/items/${itemId}/collections/${collectionId}`, {
      method: "DELETE",
    });
  },

  // Tags
  listTags(): Promise<TagRef[]> {
    return request<TagRef[]>("/tags");
  },
  createTag(name: string): Promise<TagRef> {
    return request<TagRef>("/tags", { method: "POST", body: { name } });
  },
  renameTag(id: string, name: string): Promise<TagRef> {
    return request<TagRef>(`/tags/${id}`, { method: "PATCH", body: { name } });
  },
  deleteTag(id: string): Promise<void> {
    return request<void>(`/tags/${id}`, { method: "DELETE" });
  },

  // Collections
  listCollections(): Promise<Collection[]> {
    return request<Collection[]>("/collections");
  },
  createCollection(name: string, description?: string): Promise<Collection> {
    return request<Collection>("/collections", { method: "POST", body: { name, description } });
  },
  updateCollection(id: string, name: string, description?: string): Promise<Collection> {
    return request<Collection>(`/collections/${id}`, {
      method: "PATCH",
      body: { name, description },
    });
  },
  deleteCollection(id: string): Promise<void> {
    return request<void>(`/collections/${id}`, { method: "DELETE" });
  },
};
