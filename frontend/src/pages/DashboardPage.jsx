import { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
export default function DashboardPage() {
 const [myPolicies, setMyPolicies] = useState([]);
 const [availableProducts, setAvailableProducts] = useState([]);
 const [loading, setLoading] = useState(true);
 const [registeringId, setRegisteringId] = useState(null);
 const [message, setMessage] = useState("");
 const [error, setError] = useState("");
 const loadDashboard = async () => {
   setLoading(true);
   setError("");
   try {
     const [policiesRes, productsRes] = await Promise.all([
       axiosClient.get("/dashboard/policies"),
       axiosClient.get("/dashboard/available-products"),
     ]);
     setMyPolicies(policiesRes.data);
     setAvailableProducts(productsRes.data);
   } catch (err) {
     setError(err.response?.data?.message || "Failed to load dashboard data.");
   } finally {
     setLoading(false);
   }
 };
 useEffect(() => {
   loadDashboard();
 }, []);
 const handleRegister = async (productId) => {
   setRegisteringId(productId);
   setMessage("");
   setError("");
   try {
     const res = await axiosClient.post("/policies/register", {
       productId,
       startDate: new Date().toISOString().split("T")[0],
     });
     setMessage(
       `${res.data.message} Policy Number: ${res.data.policyNumber} (${res.data.installmentsGenerated} installments generated)`
     );
     await loadDashboard();
   } catch (err) {
     setError(err.response?.data?.message || "Policy registration failed.");
   } finally {
     setRegisteringId(null);
   }
 };
 if (loading) {
   return <div style={styles.container}>Loading dashboard...</div>;
 }
 return (
<div style={styles.container}>
<h2>Customer Dashboard</h2>
     {message && <div style={styles.success}>{message}</div>}
     {error && <div style={styles.error}>{error}</div>}
     {/* Section 1: My Registered Policies */}
<h3 style={styles.sectionTitle}>My Registered Policies</h3>
     {myPolicies.length === 0 ? (
<p style={styles.empty}>You have not registered for any policies yet.</p>
     ) : (
<table style={styles.table}>
<thead>
<tr>
<th style={styles.th}>Policy Number</th>
<th style={styles.th}>Policy Name</th>
<th style={styles.th}>Type</th>
<th style={styles.th}>Term (Months)</th>
<th style={styles.th}>Start Date</th>
<th style={styles.th}>Maturity Date</th>
<th style={styles.th}>Frequency</th>
<th style={styles.th}>Premium</th>
<th style={styles.th}>Sum Insured</th>
<th style={styles.th}>Status</th>
</tr>
</thead>
<tbody>
           {myPolicies.map((p) => (
<tr key={p.policyId}>
<td style={styles.td}><strong>{p.policyNumber}</strong></td>
<td style={styles.td}>{p.policyName}</td>
<td style={styles.td}>{p.policyType}</td>
<td style={styles.td}>{p.termMonths}</td>
<td style={styles.td}>{p.startDate}</td>
<td style={styles.td}>{p.maturityDate}</td>
<td style={styles.td}>{p.premiumFrequency}</td>
<td style={styles.td}>₹{p.premiumAmount}</td>
<td style={styles.td}>₹{p.sumInsured}</td>
<td style={styles.td}>
<span style={styles.badge}>{p.status}</span>
</td>
</tr>
           ))}
</tbody>
</table>
     )}
     {/* Section 2: Available Insurance Products */}
<h3 style={styles.sectionTitle}>Available Insurance Products</h3>
     {availableProducts.length === 0 ? (
<p style={styles.empty}>No more available products to register.</p>
     ) : (
<table style={styles.table}>
<thead>
<tr>
<th style={styles.th}>Code</th>
<th style={styles.th}>Policy Name</th>
<th style={styles.th}>Type</th>
<th style={styles.th}>Term (Months)</th>
<th style={styles.th}>Sum Insured</th>
<th style={styles.th}>Frequency</th>
<th style={styles.th}>Premium</th>
<th style={styles.th}>Entry Age</th>
<th style={styles.th}>Action</th>
</tr>
</thead>
<tbody>
           {availableProducts.map((prod) => (
<tr key={prod.productId}>
<td style={styles.td}>{prod.productCode}</td>
<td style={styles.td}>{prod.policyName}</td>
<td style={styles.td}>{prod.policyType}</td>
<td style={styles.td}>{prod.termMonths}</td>
<td style={styles.td}>₹{prod.sumInsured}</td>
<td style={styles.td}>{prod.premiumFrequency}</td>
<td style={styles.td}>₹{prod.premiumAmount}</td>
<td style={styles.td}>{prod.minEntryAge} - {prod.maxEntryAge} yrs</td>
<td style={styles.td}>
<button
                   onClick={() => handleRegister(prod.productId)}
                   disabled={registeringId === prod.productId}
                   style={styles.registerBtn}
>
                   {registeringId === prod.productId ? "Registering..." : "Register"}
</button>
</td>
</tr>
           ))}
</tbody>
</table>
     )}
</div>
 );
}
const styles = {
 container: { padding: "24px", maxWidth: "1200px", margin: "0 auto" },
 sectionTitle: { marginTop: "28px", marginBottom: "12px", color: "#0f4c81" },
 table: {
   width: "100%",
   borderCollapse: "collapse",
   backgroundColor: "#fff",
   boxShadow: "0 1px 4px rgba(0,0,0,0.08)",
 },
 th: {
   textAlign: "left",
   padding: "10px",
   backgroundColor: "#eaf1f8",
   borderBottom: "2px solid #cbd5e1",
   fontSize: "13px",
 },
 td: {
   padding: "10px",
   borderBottom: "1px solid #e2e8f0",
   fontSize: "14px",
 },
 badge: {
   padding: "4px 8px",
   borderRadius: "12px",
   backgroundColor: "#dcfce7",
   color: "#166534",
   fontSize: "12px",
   fontWeight: "bold",
 },
 registerBtn: {
   padding: "6px 12px",
   backgroundColor: "#0f4c81",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   cursor: "pointer",
 },
 success: {
   backgroundColor: "#dcfce7",
   color: "#166534",
   padding: "12px",
   borderRadius: "4px",
   marginBottom: "16px",
 },
 error: {
   backgroundColor: "#fdecea",
   color: "#b71c1c",
   padding: "12px",
   borderRadius: "4px",
   marginBottom: "16px",
 },
 empty: { color: "#64748b", fontStyle: "italic" },
};