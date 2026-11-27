import { useState } from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Navbar from "./components/Navbar";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import RecommendationsPage from "./pages/RecommendationsPage";
import PaymentsPage from "./pages/PaymentsPage";
import SearchPoliciesPage from "./pages/SearchPoliciesPage";
export default function App() {
 const [customer, setCustomer] = useState(() => {
   const saved = sessionStorage.getItem("customer");
   return saved ? JSON.parse(saved) : null;
 });
 return (
<BrowserRouter>
     {customer && <Navbar customer={customer} onLogout={() => setCustomer(null)} />}
<Routes>
<Route
         path="/login"
         element={customer ? <Navigate to="/dashboard" /> : <LoginPage onLogin={setCustomer} />}
       />
<Route
         path="/dashboard"
         element={customer ? <DashboardPage /> : <Navigate to="/login" />}
       />
<Route
         path="/recommendations"
         element={
           customer ? <RecommendationsPage customer={customer} /> : <Navigate to="/login" />
         }
       />
<Route
         path="/payments"
         element={customer ? <PaymentsPage /> : <Navigate to="/login" />}
       />
<Route
         path="/search"
         element={customer ? <SearchPoliciesPage /> : <Navigate to="/login" />}
       />
<Route path="*" element={<Navigate to={customer ? "/dashboard" : "/login"} />} />
</Routes>
</BrowserRouter>
 );
}