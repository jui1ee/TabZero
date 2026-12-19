import { useState } from "react";
import ItemList from "../components/ItemList";

export default function InboxPage() {
  const [sort, setSort] = useState("NEWEST");
  return (
    <section>
      <div className="page-header">
        <h1>Inbox</h1>
        <label className="sort-control">
          Sort
          <select value={sort} onChange={(e) => setSort(e.target.value)}>
            <option value="NEWEST">Newest</option>
            <option value="OLDEST">Oldest</option>
            <option value="TITLE">Title</option>
          </select>
        </label>
      </div>
      <ItemList
        params={{ archived: false, sort }}
        emptyMessage="Your library is empty. Click “Save link” to add your first item."
      />
    </section>
  );
}
