// ฟังก์ชันกลางเรียก API (เหมือน api.js เดิม) — cookie session ถูกส่งอัตโนมัติเพราะผ่าน proxy origin เดียวกัน
export async function callApi(method, url, body) {
  const options = { method, headers: { "Content-Type": "application/json" } };
  if (body) options.body = JSON.stringify(body);

  const response = await fetch(url, options);
  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(data?.message ?? `เกิดข้อผิดพลาด (${response.status})`);
  }
  return data;
}
