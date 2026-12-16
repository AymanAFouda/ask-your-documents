import type { UploadedDocument } from "../../types/types"
import FileIcon from "./FileIcon";
import { FaRegCircleXmark } from "react-icons/fa6";

interface DocumentItemProps {
    document: UploadedDocument;
    onDelete: (documentId: string) => Promise<void>;
}

export default function DocumentItem( { document, onDelete }: DocumentItemProps ) {
    const statusStyles: Record<string, string> = {
        PROCESSING: `bg-status-processing 
            border-status-processing-border 
            hover:bg-status-processing-hover 
            hover:border-status-processing-border-hover`,

        READY: `bg-status-ready 
            border-status-ready-border
            hover:bg-status-ready-hover 
            hover:border-status-ready-border-hover`
    }

    return(
        <div 
            className={`
                flex border justify-between items-center p-2 rounded-lg
                ${document.status? statusStyles[document.status] : statusStyles["READY"]}
            `}
        >
            <div className="min-w-0 flex-1">
                <div className="flex items-center gap-1">
                    <FileIcon contentType={document.contentType} />
                    <span 
                        className="ml-0.5 mr-2 min-w-0 flex-1 truncate font-primary text-sm" 
                        title={document.fileName}
                    >
                        {document.fileName}
                    </span>
                </div>
            </div>
            <button
                type="button"
                aria-label={`Delete ${document.fileName}`}
                title="Delete document"
                onClick={() => onDelete(document.id)}
                className="shrink-0 cursor-pointer text-primary hover:text-danger"
            >
                <FaRegCircleXmark size={24} />
            </button>
        </div>
    )
}