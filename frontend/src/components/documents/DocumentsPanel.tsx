import DocumentList from "./DocumentList";
import DocumentUpload from "./DocumentUpload";

import type { UploadedDocument } from "../../types/types";


interface DocumentsPanelProps {
    documentList: UploadedDocument[];
    isUploading: boolean;
    onUpload: (file: File) => Promise<void>;
    onDelete: (documentId: string) => Promise<void>;
    deletingDocumentId: string | null;
    isDocPanelOpen: boolean;
}

export default function DocumentsPanel({ documentList, isUploading, onUpload, onDelete, deletingDocumentId, isDocPanelOpen }: DocumentsPanelProps) {
    return(
        <aside
            id="documents-panel"
            aria-label="Documents panel"
            className={`
                fixed inset-y-0 left-0 z-50
                flex flex-col h-dvh min-h-0 w-85 max-w-[80vw]
                border-r-1 border-border bg-surface shadow-xl
                transition-transform duration-300 ease-in-out
                ${isDocPanelOpen ? "translate-x-0" : "-translate-x-full"}

                md:static md:h-auto md:w-60 md:max-w-none
                md:translate-x-0 md:shadow-none lg:w-85
            `}
        >
            <DocumentList
                documentList={documentList}
                onDelete={onDelete}
                deletingDocumentId={deletingDocumentId}
            />

            <DocumentUpload
                isUploading={isUploading}
                onUpload={onUpload}
            />
        </aside>
    )
}