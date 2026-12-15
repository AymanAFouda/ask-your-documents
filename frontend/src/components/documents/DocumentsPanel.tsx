import DocumentList from "./DocumentList";
import DocumentUpload from "./DocumentUpload";
import type { UploadedDocument } from "../../types/types";

interface DocumentsPanelProps {
  documents: UploadedDocument[]
}

export default function DocumentsPanel({ documents }: DocumentsPanelProps) {
    return(
        <aside className="flex flex-col w-85 shrink-0 border-r-1 border-border">
            <DocumentList documents={documents} />
            <DocumentUpload />
        </aside>
    )
}