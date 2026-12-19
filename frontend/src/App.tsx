import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./auth/AuthContext";
import Layout from "./components/Layout";
import ProtectedRoute from "./components/ProtectedRoute";
import CollectionsPage from "./pages/CollectionsPage";
import InboxPage from "./pages/InboxPage";
import ItemDetailPage from "./pages/ItemDetailPage";
import LibraryViewPage from "./pages/LibraryViewPage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import SearchPage from "./pages/SearchPage";
import SettingsPage from "./pages/SettingsPage";
import TagsPage from "./pages/TagsPage";

export default function App() {
  const { loading } = useAuth();
  if (loading) {
    return <div className="center-screen">Loading…</div>;
  }
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route path="/" element={<InboxPage />} />
        <Route path="/starred" element={<LibraryViewPage key="starred" variant="starred" />} />
        <Route path="/archive" element={<LibraryViewPage key="archive" variant="archive" />} />
        <Route path="/collections" element={<CollectionsPage />} />
        <Route path="/collections/:id" element={<LibraryViewPage key="collection" variant="collection" />} />
        <Route path="/tags" element={<TagsPage />} />
        <Route path="/tags/:id" element={<LibraryViewPage key="tag" variant="tag" />} />
        <Route path="/search" element={<SearchPage />} />
        <Route path="/items/:id" element={<ItemDetailPage />} />
        <Route path="/settings" element={<SettingsPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
