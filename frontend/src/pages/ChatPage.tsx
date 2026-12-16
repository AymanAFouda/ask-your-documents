import { useEffect, useState } from "react";
import ChatWindow from "../components/chat/ChatWindow";
import DocumentsPanel from "../components/documents/DocumentsPanel";
import type { UploadedDocument } from "../types/types";
import { deleteDocument, getDocuments, uploadDocument } from "../services/api";


export default function ChatPage() {
    const [documentList, setDocumentList] = useState<UploadedDocument[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [isUploading, setIsUploading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    // Load documents from backend when page loads
    useEffect(() => {
        const fetchDocuments = async () => {
            try {
                setIsLoading(true);
                setError(null);

                const data = await getDocuments();
                setDocumentList(data);
            } catch(err) {
                setError(err instanceof Error ? err.message : "failed to load documents");
            } finally {
                setIsLoading(false);
            }
        };

        fetchDocuments();
    }, []);

    // Handle file uploads
    const handleUpload = async (file: File) => {
        try {
            setIsUploading(true);
            setError(null);

            const uploadedDocument: UploadedDocument = await uploadDocument(file);

            setDocumentList(current => [...current, uploadedDocument]);

        } catch(err) {
            setError(err instanceof Error ? err.message : "failed to upload the document");
        } finally {
            setIsUploading(false);
        }
    }

    // Handle deleting files
    const handleDelete = async (documentId: string) => {
        try {
            setError(null)

            await deleteDocument(documentId);

            setDocumentList(currect => 
                currect.filter(document => document.id !== documentId));
        } catch(err) {
            setError(err instanceof Error ? err.message : "Failed to delete the document");
        }
    }

    return(
        <div className="flex w-full">
            <DocumentsPanel
                documentList={documentList}
                isUploading={isUploading}
                onUpload={handleUpload}
                onDelete={handleDelete}
            />
            <ChatWindow />
        </div>
    )
}