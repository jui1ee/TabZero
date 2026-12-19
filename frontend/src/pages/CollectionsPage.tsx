import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, ApiError } from "../api/client";
import type { Collection } from "../api/types";

export default function CollectionsPage() {
  const [collections, setCollections] = useState<Collection[]>([]);
  const [loading, setLoading] = useState(true);
  const [name, setName] = useState("");
  const [error, setError] = useState<string | null>(null);

  function load() {
    setLoading(true);
    api
      .listCollections()
      .then(setCollections)
      .catch((e) => setError(e instanceof ApiError ? e.message : "Could not load collections."))
      .finally(() => setLoading(false));
  }

  useEffect(load, []);

  async function create(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.createCollection(name.trim());
      setName("");
      load();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not create collection.");
    }
  }

  async function remove(id: string) {
    if (!confirm("Delete this collection? Saved items will stay in your library.")) return;
    await api.deleteCollection(id);
    load();
  }

  return (
    <section>
      <div className="page-header">
        <h1>Collections</h1>
      </div>
      <form className="inline-form" onSubmit={create}>
        <input
          placeholder="New collection name"
          value={name}
          onChange={(e) => setName(e.target.value)}
        />
        <button className="btn-primary" type="submit" disabled={!name.trim()}>
          Create
        </button>
      </form>
      {error && <p className="error">{error}</p>}
      {loading ? (
        <div className="state">Loading…</div>
      ) : collections.length === 0 ? (
        <div className="state empty">No collections yet. Create one above.</div>
      ) : (
        <ul className="simple-list">
          {collections.map((c) => (
            <li key={c.id}>
              <Link to={`/collections/${c.id}`}>{c.name}</Link>
              <button className="btn-link danger" onClick={() => remove(c.id)}>
                Delete
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
