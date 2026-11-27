import { useState } from "react";
import axiosClient from "../api/axiosClient";
export default function RecommendationsPage({ customer }) {
 const [dateOfBirth, setDateOfBirth] = useState(customer?.dateOfBirth || "");
 const [insuranceGoals, setInsuranceGoals] = useState("Family health and long-term financial protection");
 const [preferredTerm, setPreferredTerm] = useState("Long Term");
 const [preferredPolicyType, setPreferredPolicyType] = useState("TERM");
 const [result, setResult] = useState(null);
 const [loading, setLoading] = useState(false);
 const [registeringId, setRegisteringId] = useState(null);
 const [message, setMessage] = useState("");
 const [error, setError] = useState("");
 const handleGenerate = async (e) => {
   e.preventDefault();
   setLoading(true);
   setError("");
   setMessage("");
   setResult(null);
   try {
     const res = await axiosClient.post("/recommendations/generate", {
       dateOfBirth: dateOfBirth || null,
       insuranceGoals,
       preferredTerm,
       preferredPolicyType,
     });
     setResult(res.data);
   } catch (err) {
     setError(err.response?.data?.message || "Failed to generate AI recommendations.");
   } finally {
     setLoading(false);
   }
 };
 const handleRegister = async (item) => {
   setRegisteringId(item.productId);
   setError("");
   setMessage("");
   try {
     const res = await axiosClient.post("/policies/register", {
       productId: item.productId,
       startDate: new Date().toISOString().split("T")[0],
       recommendationItemId: item.recommendationItemId,
     });
     setMessage(
       `${res.data.message} Policy Number: ${res.data.policyNumber} (${res.data.installmentsGenerated} installments generated)`
     );
     // Remove registered item from current list
     setResult((prev) =>
       prev
         ? {
             ...prev,
             recommendations: prev.recommendations.filter(
               (r) => r.productId !== item.productId
             ),
           }
         : null
     );
   } catch (err) {
     setError(err.response?.data?.message || "Policy registration failed.");
   } finally {
     setRegisteringId(null);
   }
 };
 return (
<div style={styles.container}>
<h2>AI Insurance Recommendations</h2>
<form onSubmit={handleGenerate} style={styles.form}>
<div style={styles.row}>
<div style={styles.field}>
<label style={styles.label}>Date of Birth</label>
<input
             type="date"
             value={dateOfBirth}
             onChange={(e) => setDateOfBirth(e.target.value)}
             style={styles.input}
           />
</div>
<div style={styles.field}>
<label style={styles.label}>Preferred Policy Type</label>
<select
             value={preferredPolicyType}
             onChange={(e) => setPreferredPolicyType(e.target.value)}
             style={styles.input}
>
<option value="">Any</option>
<option value="TERM">TERM</option>
<option value="HEALTH">HEALTH</option>
<option value="SAVINGS">SAVINGS</option>
</select>
</div>
<div style={styles.field}>
<label style={styles.label}>Preferred Term</label>
<input
             type="text"
             value={preferredTerm}
             onChange={(e) => setPreferredTerm(e.target.value)}
             placeholder="e.g., 10 years, Long Term"
             style={styles.input}
           />
</div>
</div>
<div style={styles.field}>
<label style={styles.label}>Insurance Goals</label>
<textarea
           rows="2"
           value={insuranceGoals}
           onChange={(e) => setInsuranceGoals(e.target.value)}
           placeholder="Describe your protection or savings goals..."
           style={styles.textarea}
         />
</div>
<button type="submit" disabled={loading} style={styles.submitBtn}>
         {loading ? "Generating Recommendations..." : "Get AI Recommendations"}
</button>
</form>
     {message && <div style={styles.success}>{message}</div>}
     {error && <div style={styles.error}>{error}</div>}
     {result && (
<div style={{ marginTop: "24px" }}>
<div style={styles.meta}>
<strong>Calculated Age:</strong> {result.calculatedAge} yrs &nbsp;|&nbsp;{" "}
<strong>Model Used:</strong> {result.modelName} &nbsp;|&nbsp;{" "}
<strong>Request ID:</strong> #{result.recommendationRequestId}
</div>
         {result.recommendations.length === 0 ? (
<p style={styles.empty}>All recommended products have been registered.</p>
         ) : (
<div style={styles.cardGrid}>
             {result.recommendations.map((item) => (
<div key={item.recommendationItemId} style={styles.card}>
<div style={styles.cardHeader}>
<span style={styles.rank}>#{item.rankOrder}</span>
<span
                     style={
                       item.suitability === "HIGH"
                         ? styles.highBadge
                         : styles.medBadge
                     }
>
                     {item.suitability} SUITABILITY
</span>
</div>
<h3 style={{ margin: "10px 0 4px", color: "#0f4c81" }}>
                   {item.policyName}
</h3>
<p style={styles.code}>
                   {item.productCode} • {item.policyType}
</p>
<p style={styles.reason}>{item.recommendationReason}</p>
<div style={styles.details}>
<div><strong>Term:</strong> {item.termMonths} months</div>
<div><strong>Sum Insured:</strong> ₹{item.sumInsured}</div>
<div>
<strong>Premium:</strong> ₹{item.premiumAmount} ({item.premiumFrequency})
</div>
</div>
<button
                   onClick={() => handleRegister(item)}
                   disabled={registeringId === item.productId}
                   style={styles.registerBtn}
>
                   {registeringId === item.productId
                     ? "Registering..."
                     : "Register This Policy"}
</button>
</div>
             ))}
</div>
         )}
</div>
     )}
</div>
 );
}
const styles = {
 container: { padding: "24px", maxWidth: "1100px", margin: "0 auto" },
 form: {
   backgroundColor: "#fff",
   padding: "20px",
   borderRadius: "8px",
   boxShadow: "0 1px 4px rgba(0,0,0,0.08)",
   marginBottom: "20px",
 },
 row: { display: "flex", gap: "16px", flexWrap: "wrap", marginBottom: "14px" },
 field: { flex: 1, minWidth: "200px", display: "flex", flexDirection: "column" },
 label: { fontWeight: "500", fontSize: "14px", marginBottom: "6px" },
 input: { padding: "8px", borderRadius: "4px", border: "1px solid #cbd5e1" },
 textarea: {
   padding: "8px",
   borderRadius: "4px",
   border: "1px solid #cbd5e1",
   marginBottom: "14px",
 },
 submitBtn: {
   padding: "10px 18px",
   backgroundColor: "#0f4c81",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   fontWeight: "bold",
   cursor: "pointer",
 },
 meta: {
   backgroundColor: "#eaf1f8",
   padding: "10px 14px",
   borderRadius: "6px",
   marginBottom: "16px",
   fontSize: "14px",
 },
 cardGrid: {
   display: "grid",
   gridTemplateColumns: "repeat(auto-fill, minmax(300px, 1fr))",
   gap: "16px",
 },
 card: {
   backgroundColor: "#fff",
   padding: "18px",
   borderRadius: "8px",
   boxShadow: "0 1px 6px rgba(0,0,0,0.1)",
   display: "flex",
   flexDirection: "column",
   justifyContent: "space-between",
 },
 cardHeader: { display: "flex", justifyContent: "space-between", alignItems: "center" },
 rank: { fontWeight: "bold", color: "#64748b" },
 highBadge: {
   padding: "4px 8px",
   borderRadius: "12px",
   backgroundColor: "#dcfce7",
   color: "#166534",
   fontSize: "11px",
   fontWeight: "bold",
 },
 medBadge: {
   padding: "4px 8px",
   borderRadius: "12px",
   backgroundColor: "#fef9c3",
   color: "#854d0e",
   fontSize: "11px",
   fontWeight: "bold",
 },
 code: { fontSize: "12px", color: "#64748b", margin: "0 0 10px" },
 reason: { fontSize: "14px", color: "#334155", marginBottom: "14px" },
 details: {
   fontSize: "13px",
   backgroundColor: "#f8fafc",
   padding: "10px",
   borderRadius: "6px",
   marginBottom: "14px",
   lineHeight: "1.6",
 },
 registerBtn: {
   padding: "8px 12px",
   backgroundColor: "#16a34a",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   fontWeight: "bold",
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
