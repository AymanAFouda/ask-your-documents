import type { ChatMessage } from "../../types/types";


interface UserChatMessage {
    message: ChatMessage;
    key: string;
}

export default function UserChatMessage({ message, key }: UserChatMessage) {
    return(
        <div 
            key={key} 
            className="
                mb-6 w-fit max-w-xl bg-user-message 
                rounded-2xl py-2 px-4 ml-auto
            "
        >
            <span>{message.content}</span>
        </div>
    )
}