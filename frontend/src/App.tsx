import { BrowserRouter, Navigate, Route, Routes } from "react-router";
import { Toaster } from "sonner";
import BaseLayout from "./components/layout/BaseLayout";
import ChatPage from "./pages/ChatPage";

function App() {
  return (
    <BrowserRouter>
      <Toaster 
        position="top-center"
        theme="light"
        closeButton
        toastOptions={{
          duration: 4000,
          style: {
            background: "var(--color-surface)",
            color: "var(--color-foreground)",
            border: "1px solid var(--color-border)"
          }
        }}
      />
      <Routes>
        <Route element={<BaseLayout />}>
          <Route path="/" element={<ChatPage />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
