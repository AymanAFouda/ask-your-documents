import { Outlet } from "react-router";
import Header from "./Header";

export default function BaseLayout() {
    return (
        <div className="flex flex-col h-dvh overflow-hidden">
            <Header />
            
            <main className="flex-1 flex min-h-0 min-w-0">
                <Outlet />
            </main>
        </div>
    )
}