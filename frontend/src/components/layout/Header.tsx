export default function Header() {
    return(
        <header className="shrink-0">
            <div 
                className="
                    flex px-5 py-4 bg-app-background text-primary
                    items-center justify-center border-b-1 border-border
                    md:py-3 md:border-none md:justify-start md:bg-app-header
                    md:text-header-foreground
                "
            >
                <span className="font-brand text-2xl font-bold ">
                    AskYourDocuments
                </span>
            </div>
        </header>
    )
}