import { useAuth } from "../auth/AuthContext";

export default function SettingsPage() {
  const { user } = useAuth();
  return (
    <section>
      <div className="page-header">
        <h1>Settings</h1>
      </div>
      <div className="settings-card">
        <h2>Profile</h2>
        <dl className="settings-list">
          <dt>Name</dt>
          <dd>{user?.displayName}</dd>
          <dt>Email</dt>
          <dd>{user?.email}</dd>
          <dt>Email verified</dt>
          <dd>{user?.emailVerified ? "Yes" : "Not yet"}</dd>
          <dt>Member since</dt>
          <dd>{user ? new Date(user.createdAt).toLocaleDateString() : "—"}</dd>
        </dl>
        <p className="muted">
          Your library is private by default. Password changes, data export, OAuth sign-in and AI
          features arrive in later releases.
        </p>
      </div>
    </section>
  );
}
