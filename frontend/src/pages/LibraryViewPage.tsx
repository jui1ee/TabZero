import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { api, type LibraryParams } from "../api/client";
import ItemList from "../components/ItemList";

type Variant = "starred" | "archive" | "collection" | "tag";

export default function LibraryViewPage({ variant }: { variant: Variant }) {
  const { id } = useParams();
  const [title, setTitle] = useState("");

  useEffect(() => {
    let active = true;
    if (variant === "collection" && id) {
      api
        .listCollections()
        .then((cs) => {
          const found = cs.find((c) => c.id === id);
          if (active) setTitle(found ? found.name : "Collection");
        })
        .catch(() => active && setTitle("Collection"));
    } else if (variant === "tag" && id) {
      api
        .listTags()
        .then((ts) => {
          const found = ts.find((t) => t.id === id);
          if (active) setTitle(found ? `#${found.name}` : "Tag");
        })
        .catch(() => active && setTitle("Tag"));
    } else {
      setTitle(variant === "starred" ? "Starred" : "Archive");
    }
    return () => {
      active = false;
    };
  }, [variant, id]);

  const params: LibraryParams =
    variant === "starred"
      ? { starred: true, archived: false }
      : variant === "archive"
        ? { archived: true }
        : variant === "collection"
          ? { collectionId: id, archived: false }
          : { tag: id, archived: false };

  const empty =
    variant === "starred"
      ? "No starred items yet."
      : variant === "archive"
        ? "Your archive is empty."
        : "No items here yet.";

  return (
    <section>
      <div className="page-header">
        <h1>{title || "Library"}</h1>
      </div>
      <ItemList params={params} emptyMessage={empty} />
    </section>
  );
}
