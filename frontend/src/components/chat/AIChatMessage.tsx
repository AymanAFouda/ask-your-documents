import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";

import type { ChatMessage } from "../../types/types";


interface AIChatMessageProps {
    message: ChatMessage;
}

export default function AIChatMessage({ message}: AIChatMessageProps) {
    return(
        <div className="pr-6 mb-5">
            <div className="prose max-w-none font-primary">
                <ReactMarkdown remarkPlugins={[remarkGfm]}>{message.content}</ReactMarkdown>
            </div>

            {(message.sources?.length ?? 0) > 0 && (
                <section aria-labelledby={`sources-heading-${message.id}`}>
                    <h3
                        id={`sources-heading-${message.id}`}
                        className="text-foreground font-semibold mt-4 mb-2"
                    >
                        Sources
                    </h3>
                    
                    <ul className="ml-3">
                        {message.sources?.map((source) => (
                            <li
                                key={`${source.sourceNumber}-${source.fileName}`}
                                className="my-2 text-foreground tracking-wide"
                            >
                                {`§${source.sourceNumber} — ${source.fileName}`}
                                {source.pageNumbers &&
                                    ` • Page ${source.pageNumbers.join(", ")}`}
                            </li>
                        ))}
                    </ul>
                </section>
            )}
            
        </div>
    )
}