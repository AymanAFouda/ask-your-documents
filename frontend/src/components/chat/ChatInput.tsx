import { useRef, useState } from "react";
import type { ChangeEvent, SubmitEvent, KeyboardEvent } from "react";
import { FaArrowUp } from "react-icons/fa6";


interface ChatInputProps {
    onSend: (message: string) => Promise<void>;
    isSending: boolean;
}

const MAX_HEIGHT = 192;

export default function ChatInput({ onSend, isSending }: ChatInputProps) {
    const [message, setMessage] = useState("");
    const textareaRef = useRef<HTMLTextAreaElement>(null);

    // Automatically adjust the textarea height based on its content.
    const resizeTextarea = (textarea: HTMLTextAreaElement) => {
        textarea.style.height = "auto";

        const newHeight = Math.min(textarea.scrollHeight, MAX_HEIGHT);

        textarea.style.height = `${newHeight}px`;
        textarea.style.overflowY =
            textarea.scrollHeight > MAX_HEIGHT ? "auto" : "hidden";
    };

    // Update the message and resize the textarea as the user types.
    const handleChange = (event: ChangeEvent<HTMLTextAreaElement>) => {
        setMessage(event.target.value);
        resizeTextarea(event.currentTarget);
    };

    // Handle Submitting user message
    const handleSubmit = async (event: SubmitEvent<HTMLFormElement>) =>  {
        event.preventDefault();

        const trimmedMessage = message.trim();

        if (!trimmedMessage || isSending) return;

        setMessage("");

        if (textareaRef.current) {
            textareaRef.current.style.height = "auto";
            textareaRef.current.style.overflowY = "hidden";
        }

        await onSend(trimmedMessage);
    };

    // Handle Pressing "enter" to submit user message
    const handleKeyDown = (event: KeyboardEvent<HTMLTextAreaElement>) => {
        if (
            event.key === "Enter" &&
            !event.shiftKey &&
            !event.nativeEvent.isComposing
        ) {
            event.preventDefault();
            event.currentTarget.form?.requestSubmit();
        }
    };

    return(
        <form
            onSubmit={handleSubmit}
            className="
                flex items-end gap-3 rounded-3xl border border-border
                bg-surface px-2 py-1 shadow-[0_4px_10px_rgba(0,0,0,0.2)]
            "
        >
            <label htmlFor="user-message" className="sr-only">Ask your documents</label>

            <textarea
                ref={textareaRef}
                id="user-message"
                value={message}
                onChange={handleChange}
                onKeyDown={handleKeyDown}
                placeholder="Ask your documents..."
                rows={1}
                className="
                    min-h-6 max-h-48 flex-1 resize-none overflow-y-auto
                    ml-4 py-2 text-body leading-chat 
                    text-foreground outline-none custom-scrollbar
                    placeholder:text-muted-foreground disabled:cursor-not-allowed
                "
            />
            
            <button
                type="submit"
                aria-label="Send message"
                disabled={!message.trim() || isSending}
                className="
                    flex size-9 shrink-0 items-center justify-center
                    rounded-full bg-primary text-white mb-0.5
                    transition-colors hover:bg-primary-hover
                    cursor-pointer
                "
            >
                <FaArrowUp size={18} />
            </button>
        </form>
    )
}