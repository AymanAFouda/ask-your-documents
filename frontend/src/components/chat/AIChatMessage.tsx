import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";

import type { ChatMessage } from "../../types/types";


interface AIChatMessageProps {
    message: ChatMessage;
    key: string;
}

export default function AIChatMessage({ message, key }: AIChatMessageProps) {
    return(
        <div key={key} className="pr-6 mb-5">
            <div className="prose max-w-none font-primary">
                <ReactMarkdown remarkPlugins={[remarkGfm]}>{message.content}</ReactMarkdown>
            </div>

            {(message.sources?.length ?? 0) > 0 && (
                <div>
                    <span className="block text-foreground font-semibold mt-4 mb-2">Sources</span>
                    <ol className="ml-3">
                        {message.sources?.map((source, index) => (
                            <li key={index} className="block my-2 text-foreground tracking-wide">
                                {`• §${source.sourceNumber} — ${source.fileName}`}
                                {source.pageNumbers && ` • Page ${source.pageNumbers.join(", ")}`}
                            </li>
                        ))}
                    </ol>
                </div>
            )}
            
        </div>
    )
}