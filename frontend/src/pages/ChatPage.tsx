import ChatWindow from "../components/chat/ChatWindow";
import DocumentsPanel from "../components/documents/DocumentsPanel";

export default function ChatPage() {
    return(
        <div className="flex w-full">
            <DocumentsPanel />
            <ChatWindow />
        </div>
    )
}