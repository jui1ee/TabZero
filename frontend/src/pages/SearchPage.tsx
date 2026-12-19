import { useSearchParams } from "react-router-dom";
import ItemList from "../components/ItemList";

export default function SearchPage() {
  const [params] = useSearchParams();
  const q = params.get("q") ?? "";

  return (
    <section>
      <div className="page-header">
        <h1>Search</h1>
      </div>
      {q ? (
        <>
          <p className="muted">
            Results for <strong>{q}</strong>
          </p>
          <ItemList
            key={q}
            mode="search"
            params={{ q, sort: "RELEVANCE" }}
            emptyMessage={`No results for “${q}”. Try a broader or different term.`}
          />
        </>
      ) : (
        <div className="state empty">Type a query in the search box above.</div>
      )}
    </section>
  );
}
