import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { callApi } from "../api.js";

export default function HomePage() {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);

  // เปิดหน้ามาก็ถาม server ว่า "ตอนนี้ฉันเป็นใคร" ถ้ายังไม่ login (401) -> กลับหน้า login
  useEffect(() => {
    callApi("GET", "/api/auth/me").then(setUser).catch(() => navigate("/"));
  }, [navigate]);

  async function handleLogout() {
    await callApi("POST", "/api/auth/logout");
    navigate("/");
  }

  return (
    <main className="card">
      <h1>สวัสดี, {user?.displayName ?? "..."}</h1>
      <dl className="profile">
        <dt>Username</dt>
        <dd>{user?.username ?? "-"}</dd>
        <dt>User ID</dt>
        <dd>{user?.id ?? "-"}</dd>
        <dt>สมัครเมื่อ</dt>
        <dd>{user ? new Date(user.createdAt).toLocaleString("th-TH") : "-"}</dd>
      </dl>
      <button className="secondary" onClick={handleLogout}>ออกจากระบบ</button>
    </main>
  );
}
