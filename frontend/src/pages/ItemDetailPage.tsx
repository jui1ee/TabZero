import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { api, ApiError } from "../api/client";
import type { Collection, ItemDetail } from "../api/types";

export default function ItemDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [item, setItem] = useState<ItemDetail | null>(null);
  const [collections, setCollections] = useState<Collection[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const [title, setTitle] = useState("");
  const [note, setNote] = useState("");
  const [status, setStatus] = useState("UNREAD");
  const [newTag, setNewTag] = useState("");
  const [addCollectionId, setAddCollectionId] = useState("");

  function hydrate(data: ItemDetail) {
    setItem(data);
    setTitle(data.titleOverride ?? "");
    setNote(data.personalNote ?? "");
    setStatus(data.readingStatus);
  }

  useEffect(() => {
    if (!id) return;
    let active = true;
    setLoading(true);
    Promise.all([api.getItem(id), api.listCollections()])
      .then(([data, cols]) => {
        if (!active) return;
        hydrate(data);
        setCollections(cols);
      })
      .catch((e) => active && setError(e instanceof ApiError ? e.message : "Could not load item."))
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, [id]);

  if (loading) return <div className="state">Loading…</div>;
  if (error) return <div className="state error">{error}</div>;
  if (!item) return null;

  async function saveEdits() {
    if (!item) return;
    setSaving(true);
    try {
      const updated = await api.updateItem(item.id, {
        title: title.trim(),
        note: note,
        readingStatus: status,
      });
      hydrate(updated);
    } catch (e) {
      alert(e instanceof ApiError ? e.message : "Could not save changes.");
    } finally {
      setSaving(false);
    }
  }

  async function act(fn: () => Promise<ItemDetail>) {
    try {
      hydrate(await fn());
    } catch (e) {
      alert(e instanceof ApiError ? e.message : "Action failed.");
    }
  }

  async function addTag() {
    const name = newTag.trim();
    if (!name || !item) return;
    try {
      const tag = await api.createTag(name);
      const updated = await api.addTag(item.id, tag.id);
      hydrate(updated);
      setNewTag("");
    } catch (e) {
      alert(e instanceof ApiError ? e.message : "Could not add tag.");
    }
  }

  async function remove() {
    if (!item || !confirm("Delete this item? This cannot be undone.")) return;
    await api.deleteItem(item.id);
    navigate("/");
  }

  const availableCollections = collections.filter(
    (c) => !item.collections.some((ic) => ic.id === c.id),
  );

  return (
    <article className="detail">
      <div className="detail-header">
        {item.thumbnailUrl && <img className="detail-thumb" src={item.thumbnailUrl} alt="" />}
        <div>
          <h1>{item.title}</h1>
          <div className="item-meta">
            <span>{item.domain}</span>
            {item.siteName && <span>· {item.siteName}</span>}
            <span>· saved {new Date(item.savedAt).toLocaleString()}</span>
          </div>
          <div className="detail-links">
            <a href={item.originalUrl} target="_blank" rel="noreferrer noopener">
              Open original ↗
            </a>
            <button
              className="btn-link"
              onClick={() => navigator.clipboard?.writeText(item.originalUrl)}
            >
              Copy link
            </button>
          </div>
        </div>
      </div>

      {item.extractionStatus !== "COMPLETED" && (
        <div className={`notice-bar status-${item.extractionStatus.toLowerCase()}`}>
          {item.extractionStatus === "FAILED" ? (
            <>
              Preview could not be fetched.{" "}
              <button className="btn-link" onClick={() => act(() => api.retryProcessing(item.id))}>
                Retry
              </button>
            </>
          ) : (
            "Fetching preview and metadata…"
          )}
        </div>
      )}

      {item.description && <p className="detail-description">{item.description}</p>}

      <div className="detail-actions">
        <button className="btn-secondary" onClick={() => act(() => api.setStar(item.id, !item.starred))}>
          {item.starred ? "★ Starred" : "☆ Star"}
        </button>
        <button
          className="btn-secondary"
          onClick={() => act(() => api.setArchive(item.id, !item.archived))}
        >
          {item.archived ? "Unarchive" : "Archive"}
        </button>
        <button className="btn-secondary danger" onClick={remove}>
          Delete
        </button>
      </div>

      <section className="detail-edit">
        <h2>Details</h2>
        <label>
          Title
          <input value={title} onChange={(e) => setTitle(e.target.value)} placeholder={item.title} />
        </label>
        <label>
          Reading status
          <select value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="UNREAD">Unread</option>
            <option value="READING">Reading</option>
            <option value="READ">Read</option>
          </select>
        </label>
        <label>
          Note
          <textarea value={note} onChange={(e) => setNote(e.target.value)} rows={4} />
        </label>
        <button className="btn-primary" onClick={saveEdits} disabled={saving}>
          {saving ? "Saving…" : "Save changes"}
        </button>
      </section>

      <section className="detail-tags">
        <h2>Tags</h2>
        <div className="chips">
          {item.tags.map((t) => (
            <span key={t.id} className="chip">
              #{t.name}
              <button className="chip-x" onClick={() => act(() => api.removeTag(item.id, t.id))}>
                ×
              </button>
            </span>
          ))}
          {item.tags.length === 0 && <span className="muted">No tags</span>}
        </div>
        <form
          className="inline-form"
          onSubmit={(e) => {
            e.preventDefault();
            addTag();
          }}
        >
          <input value={newTag} onChange={(e) => setNewTag(e.target.value)} placeholder="Add a tag" />
          <button className="btn-secondary" type="submit" disabled={!newTag.trim()}>
            Add
          </button>
        </form>
      </section>

      <section className="detail-collections">
        <h2>Collections</h2>
        <div className="chips">
          {item.collections.map((c) => (
            <span key={c.id} className="chip">
              {c.name}
              <button
                className="chip-x"
                onClick={() => act(() => api.removeFromCollection(item.id, c.id))}
              >
                ×
              </button>
            </span>
          ))}
          {item.collections.length === 0 && <span className="muted">Not in any collection</span>}
        </div>
        {availableCollections.length > 0 && (
          <div className="inline-form">
            <select value={addCollectionId} onChange={(e) => setAddCollectionId(e.target.value)}>
              <option value="">Add to collection…</option>
              {availableCollections.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
            <button
              className="btn-secondary"
              disabled={!addCollectionId}
              onClick={() => {
                const cid = addCollectionId;
                setAddCollectionId("");
                act(() => api.addToCollection(item.id, cid));
              }}
            >
              Add
            </button>
          </div>
        )}
      </section>
    </article>
  );
}
