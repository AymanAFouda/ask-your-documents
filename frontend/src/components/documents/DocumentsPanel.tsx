import DocumentList from "./DocumentList";
import DocumentUpload from "./DocumentUpload";
import type { UploadedDocument } from "../../types/types";

interface DocumentsPanelProps {
    documentList: UploadedDocument[];
    isUploading: boolean;
    onUpload: (file: File) => Promise<void>;
    onDelete: (documentId: string) => Promise<void>;
}

export default function DocumentsPanel({ documentList, isUploading, onUpload, onDelete }: DocumentsPanelProps) {
    return(
        <aside className="flex flex-col shrink-0 border-r-1 border-border w-60 lg:w-85">
            <DocumentList 
                documentList={documentList} 
                onDelete={onDelete} 
            />

            <DocumentUpload
                isUploading={isUploading}
                onUpload={onUpload}
            />
        </aside>
    )
}