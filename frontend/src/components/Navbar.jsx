import { Link, useNavigate } from "react-router-dom";
export default function Navbar({ customer, onLogout }) {
 const navigate = useNavigate();
 const handleLogout = () => {
   sessionStorage.clear();
   onLogout();
   navigate("/login");
 };
 return (
<nav style={styles.nav}>
<div style={styles.brand}>HealthDekho</div>
<div style={styles.links}>
<Link to="/dashboard" style={styles.link}>Dashboard</Link>
<Link to="/recommendations" style={styles.link}>AI Recommendations</Link>
<Link to="/payments" style={styles.link}>Pay Premium</Link>
<Link to="/search" style={styles.link}>Search Policies</Link>
</div>
<div style={styles.userSection}>
<span style={styles.userName}>Hi, {customer?.fullName}</span>
<button onClick={handleLogout} style={styles.logoutBtn}>Logout</button>
</div>
</nav>
 );
}
const styles = {
 nav: {
   display: "flex",
   justifyContent: "space-between",
   alignItems: "center",
   padding: "12px 24px",
   backgroundColor: "#0f4c81",
   color: "#fff",
 },
 brand: { fontSize: "20px", fontWeight: "bold" },
 links: { display: "flex", gap: "18px" },
 link: { color: "#fff", textDecoration: "none", fontWeight: "500" },
 userSection: { display: "flex", alignItems: "center", gap: "12px" },
 userName: { fontSize: "14px" },
 logoutBtn: {
   padding: "6px 12px",
   backgroundColor: "#e63946",
   color: "#fff",
   border: "none",
   borderRadius: "4px",
   cursor: "pointer",
 },
};