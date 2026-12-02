// เปิดหน้ามาก็ถาม server ก่อนว่า "ตอนนี้ฉันเป็นใคร"
// ถ้ายังไม่ login (server ตอบ 401) -> เด้งกลับไปหน้า login
async function loadCurrentUser() {
    try {
        const user = await callApi("GET", "/api/auth/me");
        document.getElementById("display-name").textContent = user.displayName;
        document.getElementById("username").textContent = user.username;
        document.getElementById("user-id").textContent = user.id;
        document.getElementById("created-at").textContent = new Date(user.createdAt).toLocaleString("th-TH");
    } catch (error) {
        window.location.href = "/index.html";
    }
}

document.getElementById("logout-btn").addEventListener("click", async () => {
    await callApi("POST", "/api/auth/logout");
    window.location.href = "/index.html";
});

loadCurrentUser();
