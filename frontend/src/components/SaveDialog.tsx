import { useEffect, useState } from "react";
import { api, ApiError } from "../api/client";
import type { Collection } from "../api/types";

interface Props {
  open: boolean;
  onClose: () => void;
  onSaved: () => void;
}

export default function SaveDialog({ open, onClose, onSaved }: Props) {
  const [url, setUrl] = useState("");
  const [title, setTitle] = useState("");
  const [note, setNote] = useState("");
  const [tags, setTags] = useState("");
  const [collectionId, setCollectionId] = useState("");
  const [collections, setCollections] = useState<Collection[]>([]);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    if (open) {
      setUrl("");
      setTitle("");
      setNote("");
      setTags("");
      setCollectionId("");
      setError(null);
      setMessage(null);
      api.listCollections().then(setCollections).catch(() => setCollections([]));
    }
  }, [open]);

  if (!open) return null;

  async function submit(e: React.FormEvent) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setMessage(null);
    try {
      const res = await api.saveItem({
        url: url.trim(),
        title: title.trim() || undefined,
        note: note.trim() || undefined,
        tags: tags
          .split(",")
          .map((t) => t.trim())
          .filter(Boolean),
        collectionId: collectionId || undefined,
      });
      if (res.duplicate) {
        setMessage("You already saved this link. It's in your library.");
      } else {
        onSaved();
        onClose();
      }
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not save the link.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h2>Save a link</h2>
        <form onSubmit={submit}>
          <label>
            URL
            <input
              type="text"
              value={url}
              onChange={(e) => setUrl(e.target.value)}
              placeholder="https://…"
              autoFocus
              required
            />
          </label>
          <label>
            Title (optional)
            <input type="text" value={title} onChange={(e) => setTitle(e.target.value)} />
          </label>
          <label>
            Note (optional)
            <textarea value={note} onChange={(e) => setNote(e.target.value)} rows={3} />
          </label>
          <label>
            Tags (comma separated)
            <input
              type="text"
              value={tags}
              onChange={(e) => setTags(e.target.value)}
              placeholder="reading, research"
            />
          </label>
          <label>
            Collection (optional)
            <select value={collectionId} onChange={(e) => setCollectionId(e.target.value)}>
              <option value="">— none —</option>
              {collections.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </label>
          {error && <p className="error">{error}</p>}
          {message && <p className="notice">{message}</p>}
          <div className="modal-actions">
            <button type="button" className="btn-secondary" onClick={onClose}>
              Close
            </button>
            <button type="submit" className="btn-primary" disabled={saving || !url.trim()}>
              {saving ? "Saving…" : "Save"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
