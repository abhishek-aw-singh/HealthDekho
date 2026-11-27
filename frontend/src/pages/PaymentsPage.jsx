import { useState } from "react";
import axiosClient from "../api/axiosClient";
export default function PaymentsPage() {
 const [policyNumber, setPolicyNumber] = useState("");
 const [policyDetails, setPolicyDetails] = useState(null);
 const [selectedMap, setSelectedMap] = useState({});
 const [paymentMethod, setPaymentMethod] = useState("UPI");
 const [loading, setLoading] = useState(false);
 const [paying, setPaying] = useState(false);
 const [message, setMessage] = useState("");
 const [error, setError] = useState("");
 const fetchPolicyDetails = async (numberToFetch) => {
   const trimmed = (numberToFetch || policyNumber).trim();
   if (!trimmed) {
     setError("Please enter a Policy Number.");
     return;
   }
   setLoading(true);
   setError("");
   setMessage("");
   try {
     const res = await axiosClient.get(`/payments/policy/${encodeURIComponent(trimmed)}`);
     setPolicyDetails(res.data);
     setSelectedMap({});
   } catch (err) {
     setPolicyDetails(null);
     setError(err.response?.data?.message || "Policy not found.");
   } finally {
     setLoading(false);
   }
 };
 const handleLookup = (e) => {
   e.preventDefault();
   fetchPolicyDetails(policyNumber);
 };
 const toggleInstallment = (inst) => {
   setSelectedMap((prev) => {
     const next = { ...prev };
     if (next[inst.installmentId] !== undefined) {
       delete next[inst.installmentId];
     } else {
       const defaultDue = Number(inst.remainingAmount) + Number(inst.applicablePenalty);
       next[inst.installmentId] = defaultDue.toFixed(2);
     }
     return next;
   });
 };
 const handleAmountChange = (installmentId, value) => {
   setSelectedMap((prev) => ({
     ...prev,
     [installmentId]: value,
   }));
 };
 const handlePay = async () => {
   const payments = Object.entries(selectedMap).map(([id, amt]) => ({
     installmentId: Number(id),
     amountPaid: Number(amt),
   }));
   if (payments.length === 0) {
     setError("Select at least one installment to pay.");
     return;
   }
   setPaying(true);
   setError("");
   setMessage("");
   try {
     const res = await axiosClient.post("/payments/pay", {
       policyNumber: policyDetails.policyNumber,
       paymentMethod,
       payments,
     });
     setMessage(
       `${res.data.message} Paid: ₹${res.data.totalAmountPaidNow} | Penalty: ₹${res.data.totalPenaltyApplied} | Txn Ref: ${res.data.transactionReferences.join(", ")}`
     );
     await fetchPolicyDetails(policyDetails.policyNumber);
   } catch (err) {
     setError(err.response?.data?.message || "Payment failed.");
   } finally {
     setPaying(false);
   }
 };
 const selectedCount = Object.keys(selectedMap).length;
 return (
<div style={styles.container}>
<h2>Premium Payment Management</h2>
<form onSubmit={handleLookup} style={styles.searchBar}>
<input
         type="text"
         value={policyNumber}
         onChange={(e) => setPolicyNumber(e.target.value)}
         placeholder="Enter Policy Number (e.g., HDP-2026-...)"
         style={styles.input}
       />
<button type="submit" disabled={loading} style={styles.btn}>
         {loading ? "Searching..." : "Lookup Policy"}
</button>
</form>
     {message && <div style={styles.success}>{message}</div>}
     {error && <div style={styles.error}>{error}</div>}
     {policyDetails && (
<div>
         {/* Policy Summary */}
<div style={styles.summaryCard}>
<div><strong>Policy #:</strong> {policyDetails.policyNumber}</div>
<div><strong>Customer:</strong> {policyDetails.customerName}</div>
<div><strong>Plan:</strong> {policyDetails.policyName}</div>
<div><strong>Status:</strong> <span style={styles.badge}>{policyDetails.policyStatus}</span></div>
<div><strong>Total Payable:</strong> ₹{policyDetails.totalPremiumPayable}</div>
<div><strong>Total Paid:</strong> ₹{policyDetails.totalPremiumPaid}</div>
<div><strong>Remaining:</strong> ₹{policyDetails.totalRemainingPremium}</div>
</div>
         {/* Payment Controls */}
<div style={styles.payControls}>
<div>
<label style={{ marginRight: "8px", fontWeight: "500" }}>Payment Method:</label>
<select
               value={paymentMethod}
               onChange={(e) => setPaymentMethod(e.target.value)}
               style={styles.select}
>
<option value="UPI">UPI</option>
<option value="CARD">CARD</option>
<option value="NET_BANKING">NET_BANKING</option>
</select>
</div>
<button
             onClick={handlePay}
             disabled={paying || selectedCount === 0}
             style={selectedCount === 0 ? styles.disabledBtn : styles.payBtn}
>
             {paying
               ? "Processing Payment..."
               : `Pay Selected Installments (${selectedCount})`}
</button>
</div>
         {/* Installments Table */}
<table style={styles.table}>
<thead>
<tr>
<th style={styles.th}>Select</th>
<th style={styles.th}>#</th>
<th style={styles.th}>Period</th>
<th style={styles.th}>Due Date</th>
<th style={styles.th}>Grace End</th>
<th style={styles.th}>Scheduled</th>
<th style={styles.th}>Paid</th>
<th style={styles.th}>Remaining</th>
<th style={styles.th}>Penalty</th>
<th style={styles.th}>Status</th>
<th style={styles.th}>Amount to Pay (₹)</th>
</tr>
</thead>
<tbody>
             {policyDetails.installments.map((inst) => {
               const isPaid = inst.paymentStatus === "PAID";
               const isSelected = selectedMap[inst.installmentId] !== undefined;
               return (
<tr key={inst.installmentId}>
<td style={styles.td}>
<input
                       type="checkbox"
                       disabled={isPaid}
                       checked={isSelected}
                       onChange={() => toggleInstallment(inst)}
                     />
</td>
<td style={styles.td}>{inst.installmentNumber}</td>
<td style={styles.td}>{inst.paymentPeriod}</td>
<td style={styles.td}>{inst.dueDate}</td>
<td style={styles.td}>{inst.gracePeriodEndDate}</td>
<td style={styles.td}>₹{inst.scheduledAmount}</td>
<td style={styles.td}>₹{inst.paidAmount}</td>
<td style={styles.td}>₹{inst.remainingAmount}</td>
<td style={styles.td}>₹{inst.applicablePenalty}</td>
<td style={styles.td}>
<span
                       style={
                         isPaid
                           ? styles.paidBadge
                           : inst.paymentStatus === "OVERDUE"
                           ? styles.overdueBadge
                           : styles.pendingBadge
                       }
>
                       {inst.paymentStatus}
</span>
</td>
<td style={styles.td}>
                     {isSelected ? (
<input
                         type="number"
                         step="0.01"
                         min="0.01"
                         value={selectedMap[inst.installmentId]}
                         onChange={(e) =>
                           handleAmountChange(inst.installmentId, e.target.value)
                         }
                         style={styles.amountInput}
                       />
                     ) : (
                       "-"
                     )}
</td>
</tr>
               );
             })}
</tbody>
</table>
</div>
     )}
</div>
 );
}
const styles = {
 container: { padding: "24px", maxWidth: "1200px", margin: "0 auto" },
 searchBar: { display: "flex", gap: "10px", marginBottom: "20px" },
 input: {
   flex: 1,
   maxWidth: "400px",
   padding: "10px",
   borderRadius: "4px",
   border: "1px solid #cbd5e1",
 },
 btn: {
   padding: "10px 18px",
   backgroundColor: "#0f4c81",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   fontWeight: "bold",
   cursor: "pointer",
 },
 summaryCard: {
   display: "grid",
   gridTemplateColumns: "repeat(auto-fill, minmax(220px, 1fr))",
   gap: "12px",
   backgroundColor: "#eaf1f8",
   padding: "16px",
   borderRadius: "8px",
   marginBottom: "18px",
   fontSize: "14px",
 },
 payControls: {
   display: "flex",
   justifyContent: "space-between",
   alignItems: "center",
   marginBottom: "14px",
   flexWrap: "wrap",
   gap: "12px",
 },
 select: { padding: "8px", borderRadius: "4px", border: "1px solid #cbd5e1" },
 payBtn: {
   padding: "10px 18px",
   backgroundColor: "#16a34a",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   fontWeight: "bold",
   cursor: "pointer",
 },
 disabledBtn: {
   padding: "10px 18px",
   backgroundColor: "#94a3b8",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   cursor: "not-allowed",
 },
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
 amountInput: {
   width: "90px",
   padding: "4px 6px",
   borderRadius: "4px",
   border: "1px solid #94a3b8",
 },
 badge: {
   padding: "2px 8px",
   borderRadius: "10px",
   backgroundColor: "#dbeafe",
   color: "#1e40af",
   fontWeight: "bold",
   fontSize: "12px",
 },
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
};