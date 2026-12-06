import { Outlet } from "react-router";
import Header from "./Header";
import Sidebar from "./Sidebar";

export default function BaseLayout() {
    return (
        <div className="flex min-h-screen">
            <Header />
            <Sidebar />
            
            <main className="flex-1">
                <Outlet />
            </main>
        </div>
    )
}