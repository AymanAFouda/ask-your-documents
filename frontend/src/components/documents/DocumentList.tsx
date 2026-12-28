import { IoDocumentTextOutline } from "react-icons/io5";

import DocumentItem from "./DocumentItem";

import type { UploadedDocument } from "../../types/types";


interface DocumentListProps {
    documentList: UploadedDocument[];
    onDelete: (documentId: string) => Promise<void>;
    deletingDocumentId: string | null;
}

export default function DocumentList({ documentList, onDelete, deletingDocumentId }:DocumentListProps) {
    return(
        <div className="flex-1 flex flex-col-reverse min-h-0 overflow-y-auto custom-scrollbar px-3 w-full">
            
            { documentList.length > 0 
                ? (
                    <ul className="flex flex-col gap-3 py-4">
                        {documentList.map( document => (
                            <li key={document.id}>
                                <DocumentItem
                                    document={document}
                                    onDelete={onDelete}
                                    deletingDocumentId={deletingDocumentId}
                                />
                            </li>
                        ))}
                    </ul>

                ) : (
                    
                    <div className="flex items-center mb-2">
                        <IoDocumentTextOutline size={70} color="#858995" />
                        <p className="text-muted-foreground font-bold block ml-1 mt-1">Your uploaded documents will be here.</p>
                    </div>
                )
            }

        </div>
    )
}