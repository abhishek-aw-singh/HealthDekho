import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axiosClient from "../api/axiosClient";
export default function LoginPage({ onLogin }) {
 const [email, setEmail] = useState("aarav.sharma@example.com");
 const [password, setPassword] = useState("password123");
 const [error, setError] = useState("");
 const [loading, setLoading] = useState(false);
 const navigate = useNavigate();
 const handleSubmit = async (e) => {
   e.preventDefault();
   setError("");
   setLoading(true);
   try {
     const response = await axiosClient.post("/auth/login", { email, password });
     const basicToken = btoa(`${email}:${password}`);
     sessionStorage.setItem("authToken", basicToken);
     sessionStorage.setItem("customer", JSON.stringify(response.data));
     onLogin(response.data);
     navigate("/dashboard");
   } catch (err) {
     setError(err.response?.data?.message || "Login failed. Check your credentials.");
   } finally {
     setLoading(false);
   }
 };
 return (
<div style={styles.container}>
<form onSubmit={handleSubmit} style={styles.card}>
<h2 style={styles.title}>HealthDekho Login</h2>
       {error && <div style={styles.error}>{error}</div>}
<label style={styles.label}>Email</label>
<input
         type="email"
         value={email}
         onChange={(e) => setEmail(e.target.value)}
         required
         style={styles.input}
       />
<label style={styles.label}>Password</label>
<input
         type="password"
         value={password}
         onChange={(e) => setPassword(e.target.value)}
         required
         style={styles.input}
       />
<button type="submit" disabled={loading} style={styles.button}>
         {loading ? "Signing in..." : "Sign In"}
</button>
</form>
</div>
 );
}
const styles = {
 container: {
   display: "flex",
   justifyContent: "center",
   alignItems: "center",
   minHeight: "100vh",
   backgroundColor: "#f4f7fa",
 },
 card: {
   width: "360px",
   padding: "32px",
   backgroundColor: "#fff",
   borderRadius: "8px",
   boxShadow: "0 2px 10px rgba(0,0,0,0.1)",
   display: "flex",
   flexDirection: "column",
 },
 title: { marginBottom: "20px", textAlign: "center", color: "#0f4c81" },
 label: { marginBottom: "6px", fontWeight: "500", fontSize: "14px" },
 input: {
   padding: "10px",
   marginBottom: "16px",
   borderRadius: "4px",
   border: "1px solid #ccc",
 },
 button: {
   padding: "10px",
   backgroundColor: "#0f4c81",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   fontWeight: "bold",
   cursor: "pointer",
 },
 error: {
   backgroundColor: "#fdecea",
   color: "#b71c1c",
   padding: "10px",
   borderRadius: "4px",
   marginBottom: "16px",
   fontSize: "14px",
 },
};