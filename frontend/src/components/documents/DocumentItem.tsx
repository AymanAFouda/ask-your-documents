import type { UploadedDocument } from "../../types/types"
import { TfiTrash } from "react-icons/tfi";
import { FaFilePdf } from "react-icons/fa6";
import FileIcon from "./FileIcon";

interface DocumentItemProps {
    document: UploadedDocument
}

export default function DocumentItem( { document }: DocumentItemProps ) {

    const statusStyles: Record<string, string> = {
        PROCESSING: "text-warning",
        READY: "text-success"
    }

    return(
        <div className="bg-surface-muted hover:bg-surface-hover p-2 rounded-lg flex justify-between items-center">
            <div className="flex flex-col">
                <div className="flex items-center gap-1">
                    <FileIcon contentType={document.contentType} />
                    <p className="ml-0.5">{document.filename}</p>
                </div>
                <div>
                    <span className={`text-xs font-bold ${statusStyles[document.status]}`} >{document.status}</span>
                </div>
            </div>
            <div className="shrink-0 w">
                <TfiTrash size={26} className="cursor-pointer hover:text-danger" />
            </div>
        </div>
    )
}