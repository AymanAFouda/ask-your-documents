import type { ChatMessage } from "../../types/types";


interface UserChatMessage {
    message: ChatMessage;
}

export default function UserChatMessage({ message }: UserChatMessage) {
    return(
        <li className="mb-6 w-fit max-w-xl bg-user-message rounded-2xl py-2 px-4 ml-auto">
            <p className="whitespace-pre-wrap">
                {message.content}
            </p>
        </li>
    )
}