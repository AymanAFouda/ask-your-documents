import { useState } from "react";

import { MdInfoOutline } from "react-icons/md";

import InformationPopover from "../common/InformationPopover";


export default function Header() {
    const [isPopoverOpen, setIsPopoverOpen] = useState(false);


    return(
        <header className="shrink-0">
            <div 
                className="
                    flex pl-15 pr-3 py-3 bg-app-background text-primary
                    items-center justify-between border-b-1 border-border
                    md:px-5 md:border-none md:bg-app-header
                    md:text-header-foreground
                "
            >
                <span className="font-brand text-2xl font-bold">
                    AskYourDocuments
                </span>

                {/* Information popover button */}
                <button
                    type="button"
                    
                    aria-label="About Ask Your Documents"
                    aria-haspopup="dialog"
                    aria-expanded={isPopoverOpen}
                    aria-controls="information-popover"

                    className="rounded-full cursor-pointer"
                    disabled={isPopoverOpen}
                    onClick={() => setIsPopoverOpen(current => !current)}
                >
                    <MdInfoOutline size={28} />
                </button>

                {/* Information Popover */}
                {isPopoverOpen && (
                    <div className="fixed inset-0 z-[100] flex items-center justify-center p-10">
                        {/* Backdrop */}
                        <button
                            type="button"
                            aria-label="Close information popover"
                            className="absolute inset-0 bg-black/30"
                            onClick={() => setIsPopoverOpen(false)}
                        />

                        {/* Popover */}
                        <InformationPopover />

                    </div>
                )}

            </div>
        </header>
    )
}