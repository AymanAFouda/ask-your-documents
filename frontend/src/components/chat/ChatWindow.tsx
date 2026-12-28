import ChatInput from "./ChatInput";
import AIChatMessage from "./AIChatMessage";
import UserChatMessage from "./UserChatMessage";

import type { ChatMessage } from "../../types/types";


interface ChatWindowProps {
    conversation: ChatMessage[];
    isSending: boolean;
    chatError: string | null;
    onSend: (message: string) => Promise<void>;
}

export default function ChatWindow({ conversation, isSending, chatError, onSend }: ChatWindowProps) {
    return(
        <div className="relative flex-1 min-w-0 min-h-0">

            { conversation.length > 0
                ? (
                    <div>
                        {/* Scrollable conversation area */}
                        <div className="absolute inset-0 overflow-y-auto custom-scrollbar mb-10">
                            <div className="mx-auto w-full max-w-3xl px-6 pt-6 pb-40">
                                <ol aria-label="Conversation" className="flex flex-col">
                                    {conversation.map((message) => (
                                        message.role === "user" ? (
                                            <UserChatMessage key={message.id} message={message} />
                                        ) : (
                                            <AIChatMessage key={message.id} message={message} />
                                        )
                                    ))}
                                </ol>

                                {isSending && (
                                    <p
                                        role="status"
                                        className="pr-6 mb-5 text-muted-foreground font-bold"
                                    >
                                        Searching your documents...
                                    </p>
                                )}

                                {chatError && (
                                    <p
                                        role="alert"
                                        className="pr-6 mb-5 text-danger font-bold"
                                    >
                                        {chatError}
                                    </p>
                                )}
                            </div>
                        </div>

                        {/* Composer stays at the bottom */}
                        <div className="pointer-events-none absolute inset-x-0 bottom-0 z-20 pr-2">
                            <div className="pointer-events-auto mx-auto w-full max-w-3xl px-6 pb-4 pt-8">
                                <ChatInput
                                    onSend={onSend}
                                    isSending={isSending}
                                />
                            </div>
                        </div>
                    </div>
                    
                ) : (
                    
                    <div className="mx-auto h-full w-full max-w-3xl p-6 flex flex-col justify-center items-center">
                        <span className="text-muted-foreground text-3xl text-center pb-1">
                            What would you like to ask your documents?
                        </span>

                        {/* Composer in the middle of the page when conversation is empty */}
                        <div className="pointer-events-auto mx-auto w-full px-6 py-4">
                            <ChatInput
                                onSend={onSend}
                                isSending={isSending}
                            />
                        </div>
                    </div>
                )
            }

        </div>
    )
}