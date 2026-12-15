import { useEffect, useState } from "react";
import ChatWindow from "../components/chat/ChatWindow";
import DocumentsPanel from "../components/documents/DocumentsPanel";
import type { UploadedDocument } from "../types/types";
import { getDocuments } from "../services/api";

export default function ChatPage() {
    const [documents, setDocuments] = useState<UploadedDocument[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        const fetchDocuments = async () => {
            try {
                setIsLoading(true);
                setError(null);

                const data = await getDocuments();
                setDocuments(data);
                console.log(data);

            } catch(err) {
                setError(err instanceof Error ? err.message : "failed to load documents");
            } finally {
                setIsLoading(false);
            }
        };

        fetchDocuments();
    }, []);

    return(
        <div className="flex w-full">
            <DocumentsPanel documents={documents} />
            <ChatWindow />
        </div>
    )
}