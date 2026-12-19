import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, ApiError } from "../api/client";
import type { TagRef } from "../api/types";

export default function TagsPage() {
  const [tags, setTags] = useState<TagRef[]>([]);
  const [loading, setLoading] = useState(true);
  const [name, setName] = useState("");
  const [error, setError] = useState<string | null>(null);

  function load() {
    setLoading(true);
    api
      .listTags()
      .then(setTags)
      .catch((e) => setError(e instanceof ApiError ? e.message : "Could not load tags."))
      .finally(() => setLoading(false));
  }

  useEffect(load, []);

  async function create(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.createTag(name.trim());
      setName("");
      load();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not create tag.");
    }
  }

  async function rename(tag: TagRef) {
    const next = prompt("Rename tag", tag.name);
    if (!next || next.trim() === tag.name) return;
    try {
      await api.renameTag(tag.id, next.trim());
      load();
    } catch (err) {
      alert(err instanceof ApiError ? err.message : "Could not rename tag.");
    }
  }

  async function remove(id: string) {
    if (!confirm("Delete this tag? It will be removed from all items.")) return;
    await api.deleteTag(id);
    load();
  }

  return (
    <section>
      <div className="page-header">
        <h1>Tags</h1>
      </div>
      <form className="inline-form" onSubmit={create}>
        <input placeholder="New tag name" value={name} onChange={(e) => setName(e.target.value)} />
        <button className="btn-primary" type="submit" disabled={!name.trim()}>
          Create
        </button>
      </form>
      {error && <p className="error">{error}</p>}
      {loading ? (
        <div className="state">Loading…</div>
      ) : tags.length === 0 ? (
        <div className="state empty">No tags yet.</div>
      ) : (
        <ul className="simple-list">
          {tags.map((t) => (
            <li key={t.id}>
              <Link to={`/tags/${t.id}`}>#{t.name}</Link>
              <span className="row-actions">
                <button className="btn-link" onClick={() => rename(t)}>
                  Rename
                </button>
                <button className="btn-link danger" onClick={() => remove(t.id)}>
                  Delete
                </button>
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
