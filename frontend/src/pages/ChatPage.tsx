import { useEffect, useState, useCallback, useRef } from "react";

import { RiMenu5Line } from "react-icons/ri";
import { toast } from "sonner";

import ChatWindow from "../components/chat/ChatWindow";
import DocumentsPanel from "../components/documents/DocumentsPanel";

import type {
    ChatMessage,
    UploadedDocument,
    DocumentStatus,
    DocumentStatusEvent
} from "../types/types";

import { useDocumentStatusEvents } from "../hooks/useDocumentStatusEvents";

import { DOCUMENT_STATUS_EVENTS_URL,
    getDocuments,
    uploadDocument,
    deleteDocument,
    getChatResponse
} from "../services/api";


export default function ChatPage() {

    // Conversation state
    const [conversationId, setConversationId] = useState<string | null>(null);
    const [conversation, setConversation] = useState<(ChatMessage)[]>([]);
    const [isSending, setIsSending] = useState(false);
    const [chatError, setChatError] = useState<string | null>(null);

    // Documents state
    const [documentList, setDocumentList] = useState<UploadedDocument[]>([]);
    const [isUploading, setIsUploading] = useState(false);

    // General loading state
    const [isLoading, setIsLoading] = useState(false);

    // Mobile document panel state
    const [isDocPanelOpen, setIsDocPanelOpen] = useState(false);


    // Store the latest SSE status updates to prevent an in-flight GET request
    // from overwriting a more recent status received through SSE
    const latestStatuses = useRef( new Map<string, DocumentStatus>());


    // Update the corresponding document when an SSE status event is received
    const handleDocumentStatusChanged = useCallback((event: DocumentStatusEvent) => {

        // Find the document associated with the status event.
        const document = documentList.find(
            document => document.id === event.documentId
        );

        const fileName = document?.fileName ?? "";

        const previousStatus = latestStatuses.current.get(event.documentId);

        // Store the latest status to prevent stale GET responses from overwriting it.
        latestStatuses.current.set(
            event.documentId,
            event.status
        );

        // Display a notification when document processing finishes.
        if (previousStatus !== event.status) {

            if (event.status === "READY") {
                toast.success("Document processed successfully", {
                    description: fileName
                });
            }

            if (event.status === "FAILED") {
                toast.error("Document processing failed", {
                    description: fileName
                });
            }
        }

        // Update the document status in the UI
        setDocumentList(currentDocuments => 
            currentDocuments.map(document =>
                document.id === event.documentId
                ? {
                    ...document,
                    status: event.status
                }
                : document
            )
        );
    }, []);


    // Fetch the latest document list from the backend
    // Reapply SSE updates to prevent an older GET response from overwriting them
    const refreshDocuments = useCallback(async (showErrorToast = false) => {

        try {

            const latestDocuments = await getDocuments();

            setDocumentList(
                latestDocuments.map(document => ({
                    ...document,
                    status: latestStatuses.current.get(document.id) ?? document.status
                }))
            );

        } catch(err) {

            const errorMessage = err instanceof Error
                ? err.message
                : "An unexpected error occurred.";

            if (showErrorToast) {
                toast.error("Failed to load documents", {
                    description: errorMessage
                });
            } else {
                console.error("Failed to refresh documents:", err);
            }
        }
    }, [])
    

    // Load documents when the page initially mounts
    useEffect(() => {
        void refreshDocuments(true);
    }, [refreshDocuments])


    // Subscribe to document status changes
    useDocumentStatusEvents(
        DOCUMENT_STATUS_EVENTS_URL,
        handleDocumentStatusChanged,
        refreshDocuments
    )


    // Handle document uploads
    const handleUpload = async (file: File) => {
        try {
            setIsUploading(true);

            const uploadedDocument: UploadedDocument = await uploadDocument(file);

            setDocumentList(current => [...current, uploadedDocument]);

            toast.success("Document uploaded", {
                description: `${uploadedDocument.fileName} is being processed.`
            });

        } catch(err) {
            toast.error("Upload failed", {
                description: err instanceof Error
                    ? err.message
                    : "Failed to upload document."
            });
        } finally {
            setIsUploading(false);
        }
    };

    // Handle document deletion
    const handleDelete = async (documentId: string) => {
        try {
            await deleteDocument(documentId);

            setDocumentList(currect => 
                currect.filter(document => document.id !== documentId));

            toast.success("Document deleted");

        } catch(err) {
            toast.error("Failed to delete document", {
                description: err instanceof Error
                    ? err.message
                    : "An unexpected error occurred."
            });
        }
    };

    // Handle sending a user message and receiving the AI response
    const handleSendMessage = async (content: string) => {
        const trimmedMessage: string = content.trim();

        if (!trimmedMessage || isSending) return;

        const userMessage: ChatMessage = {
            id: crypto.randomUUID(),
            role: "user",
            content: trimmedMessage
        }

        setConversation(current => [...current, userMessage]);
        setIsSending(true);
        setChatError(null);

        try {
            const response = await getChatResponse(
                conversationId,
                trimmedMessage
            );

            setConversationId(response.conversationId);

            const aiChatResponse: ChatMessage = {
                id: crypto.randomUUID(),
                role: "aichatbot",
                content: response.answer,
                sources: response.sources
            }

            setConversation(current => [...current, aiChatResponse]);

        } catch(err) {
            toast.error("Failed to get AI response", {
                description: err instanceof Error
                    ? err.message
                    : "An unexpected error occurred."
            });

            setChatError("Failed to get AI response");
        } finally {
            setIsSending(false);
        }
    };


    return(
        <div className="flex w-full">

            {/* Toggle the document panel on mobile devices. */}
            <button 
                type="button"
                aria-label={isDocPanelOpen ? "Close documents panel" : "Open documents panel"}
                aria-expanded={isDocPanelOpen}
                aria-controls="documents-panel"
                className="
                    absolute top-3 left-2 p-1.5 z-[60] text-primary
                    flex justify-center items-center rounded-full
                    border-1 border-border bg-surface
                    shadow-lg md:hidden
                "
                onClick={() => setIsDocPanelOpen((prev) => !prev)}
            >
                <RiMenu5Line
                    size={24}
                    className={`transition-transform duration-300 ease-in-out
                        ${isDocPanelOpen ? "rotate-90" : "rotate-0"}`}
                />
            </button>

            {/* Close the document panel when the mobile backdrop is clicked. */}
            {isDocPanelOpen && (
                <button
                    type="button"
                    aria-label="Close documents panel"
                    className="fixed inset-0 z-40 bg-black/40 md:hidden"
                    onClick={() => setIsDocPanelOpen(false)}
                />
            )}


            {/* Document management panel. */}
            <DocumentsPanel
                documentList={documentList}
                isUploading={isUploading}
                onUpload={handleUpload}
                onDelete={handleDelete}
                isDocPanelOpen={isDocPanelOpen}
            />

            {/* Main conversational interface. */}
            <ChatWindow 
                conversation={conversation}
                isSending={isSending}
                chatError={chatError}
                onSend={handleSendMessage}
            />

        </div>
    )
}