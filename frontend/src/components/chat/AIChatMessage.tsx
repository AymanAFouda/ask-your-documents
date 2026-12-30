import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";

import SourceAccordionItem from "./SourceAccordionItem";

import type { ChatMessage } from "../../types/types";


interface AIChatMessageProps {
    message: ChatMessage;
}

export default function AIChatMessage({ message}: AIChatMessageProps) {

    const sources = message.sources ?? [];
    const headingId = `sources-heading-${message.id}`;

    return(
        <div className="pr-6 mb-5">
            {/* Assisstant response */}
            <div className="prose max-w-none font-primary">
                <ReactMarkdown remarkPlugins={[remarkGfm]}>
                    {message.content}
                </ReactMarkdown>
            </div>

            {/* Sources */}
            {sources.length > 0 && (
                <section aria-labelledby={headingId} className="mt-5">
                    <h3
                        id={headingId}
                        className="font-heading text-sm font-bold text-foreground"
                    >
                        Sources
                    </h3>
                    
                    <ul
                        className="
                            overflow-hidden
                            bg-surface divide-y divide-border mt-1
                        "
                    >
                        {sources.map((source) => (
                            <SourceAccordionItem
                                key={`${source.sourceNumber}-${source.fileName}`}
                                source={source}
                            />
                        ))}
                    </ul>
                </section>
            )}
            
        </div>
    )
}