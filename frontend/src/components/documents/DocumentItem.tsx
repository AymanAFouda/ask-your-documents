import { FaRegCircleXmark } from "react-icons/fa6";

import FileIcon from "./FileIcon";

import type { UploadedDocument } from "../../types/types"


interface DocumentItemProps {
    document: UploadedDocument;
    onDelete: (documentId: string) => Promise<void>;
    deletingDocumentId: string | null;
}

export default function DocumentItem( { document, onDelete, deletingDocumentId }: DocumentItemProps ) {
    const statusStyles: Record<string, string> = {
        PROCESSING: `bg-status-processing 
            border-status-processing-border 
            hover:bg-status-processing-hover 
            hover:border-status-processing-border-hover`,

        READY: `bg-status-ready 
            border-status-ready-border
            hover:bg-status-ready-hover 
            hover:border-status-ready-border-hover`,
        
        FAILED: `bg-status-failed 
            border-status-failed-border
            hover:bg-status-failed-hover 
            hover:border-status-failed-border-hover`
    };

    const isDeleting: boolean = (document.id === deletingDocumentId);

    return(
        <div 
            className={`
                flex border justify-between items-center p-2 rounded-lg
                ${document.status? statusStyles[document.status] : statusStyles["READY"]}
                transition-colors duration-200
            `}
        >
            <div className="min-w-0 flex-1">
                <div className="flex items-center gap-1">
                    <FileIcon contentType={document.contentType} />

                    {/* Document name */}
                    <span
                        className="ml-0.5 mr-2 min-w-0 flex-1 truncate font-primary text-sm"
                        title={document.fileName}
                    >
                        {document.fileName}
                    </span>
                </div>
            </div>

            {/* Document delete button */}
            <button
                type="button"
                aria-label={`Delete ${document.fileName}`}
                title="Delete document"

                disabled={document.status === "PROCESSING" || isDeleting}

                onClick={() => onDelete(document.id)}

                className="
                    shrink-0 cursor-pointer text-primary hover:text-danger
                    disabled:cursor-progress disabled:text-muted-foreground
                "
            >
                <FaRegCircleXmark size={24} />
            </button>
        </div>
    )
}