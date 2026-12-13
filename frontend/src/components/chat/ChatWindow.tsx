import { mockMessages } from "../../mockData";
import AIChatMessage from "./AIChatMessage";
import ChatInput from "./ChatInput";
import UserChatMessage from "./UserChatMessage";

export default function ChatWindow() {
    return(
        <div className="relative flex-1 min-w-0 min-h-0">

            {/* Scrollable conversation area */}
            <div className="absolute inset-0 overflow-y-auto custom-scrollbar">
                <div className="mx-auto w-full max-w-3xl px-6 pt-6 pb-40">
                    {mockMessages.map( (message, index) => {
                        if ( typeof message === "string") {
                            return (<UserChatMessage message={message} key={index} />)
                        } else {
                            return (<AIChatMessage response={message} key={index} />)
                        }
                    })}
                </div>
            </div>

            {/* Composer stays at the bottom */}
            <div className="pointer-events-none absolute inset-x-0 bottom-0 z-20 pr-2">
                <div className="pointer-events-auto mx-auto w-full max-w-3xl px-6 pb-4 pt-8">
                    <ChatInput />
                </div>
            </div>
        </div>
    )
}