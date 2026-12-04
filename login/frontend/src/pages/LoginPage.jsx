import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { callApi } from "../api.js";

export default function LoginPage() {
  const navigate = useNavigate();
  // state: ค่าที่เปลี่ยนได้ — พอเปลี่ยน React จะวาดหน้าใหม่ให้เอง
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError("");
    try {
      await callApi("POST", "/api/auth/login", { username: username.trim(), password });
      navigate("/home");
    } catch (e) {
      setError(e.message);
      setLoading(false);
    }
  }

  return (
    <main className="card">
      <h1>เข้าสู่ระบบ</h1>
      <form onSubmit={handleSubmit}>
        <label htmlFor="username">Username</label>
        <input id="username" type="text" autoComplete="username" required
               value={username} onChange={(e) => setUsername(e.target.value)} />

        <label htmlFor="password">รหัสผ่าน</label>
        <input id="password" type="password" autoComplete="current-password" required
               value={password} onChange={(e) => setPassword(e.target.value)} />

        <p className="message error">{error}</p>
        <button type="submit" disabled={loading}>เข้าสู่ระบบ</button>
      </form>
      <p className="switch">ยังไม่มีบัญชี? <Link to="/register">สมัครสมาชิก</Link></p>
    </main>
  );
}
