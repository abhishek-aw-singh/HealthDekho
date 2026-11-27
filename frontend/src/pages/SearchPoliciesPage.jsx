import { useState } from "react";
import axiosClient from "../api/axiosClient";
export default function SearchPoliciesPage() {
 const [policyNumber, setPolicyNumber] = useState("");
 const [customerName, setCustomerName] = useState("");
 const [dateOfBirth, setDateOfBirth] = useState("");
 const [pageData, setPageData] = useState(null);
 const [page, setPage] = useState(0);
 const [loading, setLoading] = useState(false);
 const [error, setError] = useState("");
 const executeSearch = async (targetPage = 0) => {
   setLoading(true);
   setError("");
   try {
     const params = { page: targetPage, size: 5 };
     if (policyNumber.trim()) params.policyNumber = policyNumber.trim();
     if (customerName.trim()) params.customerName = customerName.trim();
     if (dateOfBirth) params.dateOfBirth = dateOfBirth;
     const res = await axiosClient.get("/policies/search", { params });
     setPageData(res.data);
     setPage(targetPage);
   } catch (err) {
     setPageData(null);
     setError(err.response?.data?.message || "Search failed. Check your search criteria.");
   } finally {
     setLoading(false);
   }
 };
 const handleSubmit = (e) => {
   e.preventDefault();
   executeSearch(0);
 };
 const handleClear = () => {
   setPolicyNumber("");
   setCustomerName("");
   setDateOfBirth("");
   setPageData(null);
   setError("");
 };
 return (
<div style={styles.container}>
<h2>Search Customer Insurance Policies</h2>
<form onSubmit={handleSubmit} style={styles.form}>
<div style={styles.row}>
<div style={styles.field}>
<label style={styles.label}>Policy Number</label>
<input
             type="text"
             value={policyNumber}
             onChange={(e) => setPolicyNumber(e.target.value)}
             placeholder="e.g., HDP-2026"
             style={styles.input}
           />
</div>
<div style={styles.field}>
<label style={styles.label}>Customer Name</label>
<input
             type="text"
             value={customerName}
             onChange={(e) => setCustomerName(e.target.value)}
             placeholder="e.g., Aarav"
             style={styles.input}
           />
</div>
<div style={styles.field}>
<label style={styles.label}>Date of Birth (with Policy #)</label>
<input
             type="date"
             value={dateOfBirth}
             onChange={(e) => setDateOfBirth(e.target.value)}
             style={styles.input}
           />
</div>
</div>
<div style={styles.actions}>
<button type="submit" disabled={loading} style={styles.searchBtn}>
           {loading ? "Searching..." : "Search Policies"}
</button>
<button type="button" onClick={handleClear} style={styles.clearBtn}>
           Clear
</button>
</div>
</form>
     {error && <div style={styles.error}>{error}</div>}
     {pageData && (
<div>
<p style={styles.resultMeta}>
           Found <strong>{pageData.totalElements}</strong> matching polic
           {pageData.totalElements === 1 ? "y" : "ies"}
</p>
         {pageData.content.length === 0 ? (
<p style={styles.empty}>No policies matched your search criteria.</p>
         ) : (
<>
<table style={styles.table}>
<thead>
<tr>
<th style={styles.th}>Policy #</th>
<th style={styles.th}>Customer</th>
<th style={styles.th}>DOB</th>
<th style={styles.th}>Policy Name</th>
<th style={styles.th}>Type</th>
<th style={styles.th}>Start → Maturity</th>
<th style={styles.th}>Total Payable</th>
<th style={styles.th}>Paid</th>
<th style={styles.th}>Remaining</th>
<th style={styles.th}>Payment Status</th>
</tr>
</thead>
<tbody>
                 {pageData.content.map((p) => (
<tr key={p.policyNumber}>
<td style={styles.td}><strong>{p.policyNumber}</strong></td>
<td style={styles.td}>{p.customerName}</td>
<td style={styles.td}>{p.dateOfBirth}</td>
<td style={styles.td}>{p.policyName}</td>
<td style={styles.td}>{p.policyType}</td>
<td style={styles.td}>
                       {p.startDate} → {p.maturityDate}
</td>
<td style={styles.td}>₹{p.totalPremiumPayable}</td>
<td style={styles.td}>₹{p.totalPremiumPaid}</td>
<td style={styles.td}>₹{p.remainingPremium}</td>
<td style={styles.td}>
<span
                         style={
                           p.premiumPaymentStatus === "FULLY_PAID"
                             ? styles.paidBadge
                             : p.premiumPaymentStatus === "OVERDUE"
                             ? styles.overdueBadge
                             : styles.pendingBadge
                         }
>
                         {p.premiumPaymentStatus}
</span>
</td>
</tr>
                 ))}
</tbody>
</table>
             {/* Pagination Controls */}
             {pageData.totalPages > 1 && (
<div style={styles.pagination}>
<button
                   onClick={() => executeSearch(page - 1)}
                   disabled={pageData.first || loading}
                   style={styles.pageBtn}
>
                   Previous
</button>
<span>
                   Page {pageData.number + 1} of {pageData.totalPages}
</span>
<button
                   onClick={() => executeSearch(page + 1)}
                   disabled={pageData.last || loading}
                   style={styles.pageBtn}
>
                   Next
</button>
</div>
             )}
</>
         )}
</div>
     )}
</div>
 );
}
const styles = {
 container: { padding: "24px", maxWidth: "1200px", margin: "0 auto" },
 form: {
   backgroundColor: "#fff",
   padding: "20px",
   borderRadius: "8px",
   boxShadow: "0 1px 4px rgba(0,0,0,0.08)",
   marginBottom: "20px",
 },
 row: { display: "flex", gap: "16px", flexWrap: "wrap", marginBottom: "14px" },
 field: { flex: 1, minWidth: "220px", display: "flex", flexDirection: "column" },
 label: { fontWeight: "500", fontSize: "14px", marginBottom: "6px" },
 input: { padding: "8px", borderRadius: "4px", border: "1px solid #cbd5e1" },
 actions: { display: "flex", gap: "10px" },
 searchBtn: {
   padding: "10px 18px",
   backgroundColor: "#0f4c81",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   fontWeight: "bold",
   cursor: "pointer",
 },
 clearBtn: {
   padding: "10px 16px",
   backgroundColor: "#e2e8f0",
   color: "#334155",
   border: "none",
   borderRadius: "4px",
   cursor: "pointer",
 },
 resultMeta: { marginBottom: "10px", fontSize: "14px", color: "#334155" },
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
 td: { padding: "10px", borderBottom: "1px solid #e2e8f0", fontSize: "13px" },
 paidBadge: {
   padding: "3px 8px",
   borderRadius: "10px",
   backgroundColor: "#dcfce7",
   color: "#166534",
   fontWeight: "bold",
   fontSize: "11px",
 },
 pendingBadge: {
   padding: "3px 8px",
   borderRadius: "10px",
   backgroundColor: "#fef9c3",
   color: "#854d0e",
   fontWeight: "bold",
   fontSize: "11px",
 },
 overdueBadge: {
   padding: "3px 8px",
   borderRadius: "10px",
   backgroundColor: "#fdecea",
   color: "#b71c1c",
   fontWeight: "bold",
   fontSize: "11px",
 },
 pagination: {
   display: "flex",
   justifyContent: "center",
   alignItems: "center",
   gap: "16px",
   marginTop: "18px",
 },
 pageBtn: {
   padding: "6px 14px",
   backgroundColor: "#0f4c81",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   cursor: "pointer",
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