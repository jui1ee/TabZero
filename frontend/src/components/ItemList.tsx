import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, ApiError, type LibraryParams } from "../api/client";
import type { ItemListItem, Page } from "../api/types";

interface Props {
  params: LibraryParams;
  mode?: "library" | "search";
  emptyMessage?: string;
}

function StatusBadge({ status }: { status: string }) {
  const label =
    status === "COMPLETED"
      ? "Ready"
      : status === "FAILED"
        ? "No preview"
        : status === "PARTIAL"
          ? "Partial"
          : "Processing…";
  return <span className={`badge badge-${status.toLowerCase()}`}>{label}</span>;
}

export default function ItemList({ params, mode = "library", emptyMessage }: Props) {
  const [page, setPage] = useState(0);
  const [data, setData] = useState<Page<ItemListItem> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Reset to first page when the underlying filter changes.
  const filterKey = JSON.stringify(params);
  useEffect(() => {
    setPage(0);
  }, [filterKey]);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);
    const call = mode === "search" ? api.search : api.listItems;
    call({ ...params, page, size: 20 })
      .then((res) => {
        if (active) setData(res);
      })
      .catch((err) => {
        if (active) setError(err instanceof ApiError ? err.message : "Could not load items.");
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [filterKey, page, mode]);

  if (loading && !data) return <div className="state">Loading…</div>;
  if (error) return <div className="state error">{error}</div>;
  if (!data || data.content.length === 0) {
    return <div className="state empty">{emptyMessage ?? "Nothing here yet."}</div>;
  }

  return (
    <>
      <ul className="item-list">
        {data.content.map((item) => (
          <li key={item.id} className="item-row">
            {item.thumbnailUrl ? (
              <img className="thumb" src={item.thumbnailUrl} alt="" loading="lazy" />
            ) : (
              <div className="thumb thumb-placeholder" aria-hidden="true" />
            )}
            <div className="item-main">
              <Link to={`/items/${item.id}`} className="item-title">
                {item.title}
              </Link>
              <div className="item-meta">
                <span>{item.domain ?? new URL(item.originalUrl).hostname}</span>
                <span>·</span>
                <span>{new Date(item.savedAt).toLocaleDateString()}</span>
                {item.starred && <span title="Starred">★</span>}
                <StatusBadge status={item.extractionStatus} />
              </div>
            </div>
            <a
              className="btn-link open-original"
              href={item.originalUrl}
              target="_blank"
              rel="noreferrer noopener"
            >
              Open ↗
            </a>
          </li>
        ))}
      </ul>
      <div className="pagination">
        <button
          className="btn-secondary"
          disabled={data.page === 0}
          onClick={() => setPage((p) => Math.max(0, p - 1))}
        >
          Previous
        </button>
        <span className="page-info">
          Page {data.page + 1} of {Math.max(1, data.totalPages)} · {data.totalElements} items
        </span>
        <button
          className="btn-secondary"
          disabled={!data.hasNext}
          onClick={() => setPage((p) => p + 1)}
        >
          Next
        </button>
      </div>
    </>
  );
}
