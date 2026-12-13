import type { UploadedDocument } from "../../types/types"
import FileIcon from "./FileIcon";
import { FaRegCircleXmark } from "react-icons/fa6";

interface DocumentItemProps {
    document: UploadedDocument
}

export default function DocumentItem( { document }: DocumentItemProps ) {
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
                ${statusStyles[document.status]}
            `}
        >
            <div className="min-w-0 flex-1">
                <div className="flex items-center gap-1">
                    <FileIcon contentType={document.contentType} />
                    <span className="ml-0.5 mr-2 min-w-0 flex-1 truncate" title={document.filename}>
                        {document.filename}
                    </span>
                </div>
            </div>
            <div className="shrink-0 w">
                <FaRegCircleXmark size={20} className="cursor-pointer text-primary hover:text-danger" />
            </div>
        </div>
    )
}