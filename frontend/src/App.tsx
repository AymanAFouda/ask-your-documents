import { BrowserRouter, Navigate, Route, Routes } from "react-router";
import { Toaster } from "react-hot-toast";

import BaseLayout from "./components/layout/BaseLayout";
import ChatPage from "./pages/ChatPage";


function App() {
  return (
    <BrowserRouter>
      <Toaster position="bottom-center"/>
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
