import type { ChatResponse } from "../../types/types";
import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";


interface AIChatMessageProps {
    response: ChatResponse;
    key: number;
}

export default function AIChatMessage({ response, key }: AIChatMessageProps) {
    return(
        <div key={key} className="pr-6 mb-5">
            <div className="prose max-w-none font-primary">
                <ReactMarkdown remarkPlugins={[remarkGfm]}>{response.content}</ReactMarkdown>
            </div>
            <div>
                <span className="block text-foreground font-semibold mt-4 mb-2">Sources</span>
                <ol className="ml-3">
                    {response.sources?.map((source, index) => (
                        <li key={index} className="block my-2 text-foreground tracking-wide">
                            {`• §${source.sourceNumber} — ${source.fileName} • Page ${source.pageNumbers.join(", ")}`}
                        </li>
                    ))}
                </ol>
            </div>
        </div>
    )
}