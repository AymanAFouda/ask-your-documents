import DocumentList from "./DocumentList";
import DocumentUpload from "./DocumentUpload";

export default function DocumentsPanel() {
    return(
        <aside className="flex flex-col w-85 shrink-0 border-r-1 border-border">
            <DocumentList />
            <DocumentUpload />
        </aside>
    )
}