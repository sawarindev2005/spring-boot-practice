// ฟังก์ชันกลางสำหรับเรียก API (ใช้ร่วมกันทุกหน้า)
// fetch จะส่ง cookie JSESSIONID ไปให้ server เองอัตโนมัติ เพราะอยู่ domain เดียวกัน

async function callApi(method, url, body) {
    const options = {
        method: method,
        headers: { "Content-Type": "application/json" },
    };
    if (body) {
        options.body = JSON.stringify(body);
    }

    const response = await fetch(url, options);
    const data = await response.json().catch(() => null);

    if (!response.ok) {
        // server ส่ง { "message": "..." } มาตอน error (ดู GlobalExceptionHandler)
        const message = data && data.message ? data.message : "เกิดข้อผิดพลาด (" + response.status + ")";
        throw new Error(message);
    }
    return data;
}

function showMessage(text, type) {
    const el = document.getElementById("message");
    el.textContent = text;
    el.className = "message " + type; // "error" หรือ "success"
}
