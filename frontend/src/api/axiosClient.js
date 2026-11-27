import axios from "axios";
const axiosClient = axios.create({
 baseURL: "http://localhost:8080/api",
 headers: {
   "Content-Type": "application/json",
 },
});
axiosClient.interceptors.request.use((config) => {
 const authToken = sessionStorage.getItem("authToken");
 if (authToken) {
   config.headers.Authorization = `Basic ${authToken}`;
 }
 return config;
});
export default axiosClient;