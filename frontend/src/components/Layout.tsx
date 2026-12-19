import { useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import SaveDialog from "./SaveDialog";

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [saveOpen, setSaveOpen] = useState(false);
  const [refreshKey, setRefreshKey] = useState(0);
  const [searchTerm, setSearchTerm] = useState("");

  function onSearch(e: React.FormEvent) {
    e.preventDefault();
    const q = searchTerm.trim();
    if (q) navigate(`/search?q=${encodeURIComponent(q)}`);
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">TabZero</div>
        <button className="btn-primary save-btn" onClick={() => setSaveOpen(true)}>
          + Save link
        </button>
        <nav>
          <NavLink to="/" end>
            Inbox
          </NavLink>
          <NavLink to="/starred">Starred</NavLink>
          <NavLink to="/collections">Collections</NavLink>
          <NavLink to="/tags">Tags</NavLink>
          <NavLink to="/archive">Archive</NavLink>
          <NavLink to="/settings">Settings</NavLink>
        </nav>
        <div className="sidebar-footer">
          <span className="user-name" title={user?.email}>
            {user?.displayName}
          </span>
          <button className="btn-link" onClick={() => logout()}>
            Sign out
          </button>
        </div>
      </aside>
      <main className="content">
        <header className="topbar">
          <form onSubmit={onSearch} className="search-form">
            <input
              type="search"
              placeholder="Search your library…"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              aria-label="Search your library"
            />
          </form>
        </header>
        <div className="page" key={refreshKey}>
          <Outlet />
        </div>
      </main>
      <SaveDialog
        open={saveOpen}
        onClose={() => setSaveOpen(false)}
        onSaved={() => setRefreshKey((k) => k + 1)}
      />
    </div>
  );
}
