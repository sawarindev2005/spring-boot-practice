import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { callApi } from "../api.js";

export default function RegisterPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ displayName: "", username: "", password: "" });
  const [message, setMessage] = useState({ text: "", type: "" });
  const [loading, setLoading] = useState(false);

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setMessage({ text: "", type: "" });
    try {
      await callApi("POST", "/api/auth/register", {
        displayName: form.displayName.trim(),
        username: form.username.trim(),
        password: form.password,
      });
      setMessage({ text: "สมัครสำเร็จ! กำลังไปหน้าเข้าสู่ระบบ...", type: "success" });
      setTimeout(() => navigate("/"), 1200);
    } catch (e) {
      setMessage({ text: e.message, type: "error" });
      setLoading(false);
    }
  }

  return (
    <main className="card">
      <h1>สมัครสมาชิก</h1>
      <form onSubmit={handleSubmit}>
        <label htmlFor="displayName">ชื่อที่แสดง</label>
        <input id="displayName" type="text" required value={form.displayName} onChange={update("displayName")} />

        <label htmlFor="username">Username</label>
        <input id="username" type="text" autoComplete="username" required value={form.username} onChange={update("username")} />
        <small>3-50 ตัว ใช้ได้เฉพาะ a-z, 0-9 และ _</small>

        <label htmlFor="password">รหัสผ่าน</label>
        <input id="password" type="password" autoComplete="new-password" required value={form.password} onChange={update("password")} />
        <small>อย่างน้อย 6 ตัวอักษร</small>

        <p className={"message " + message.type}>{message.text}</p>
        <button type="submit" disabled={loading}>สมัครสมาชิก</button>
      </form>
      <p className="switch">มีบัญชีแล้ว? <Link to="/">เข้าสู่ระบบ</Link></p>
    </main>
  );
}
