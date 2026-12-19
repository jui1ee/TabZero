/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Backend origin for API calls in production (empty in dev; the dev server proxies /api). */
  readonly VITE_API_BASE_URL?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
