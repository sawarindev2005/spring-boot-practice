const loginForm = document.getElementById("login-form");

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault(); // กันไม่ให้ form reload หน้า

    const button = loginForm.querySelector("button");
    button.disabled = true;

    try {
        await callApi("POST", "/api/auth/login", {
            username: document.getElementById("username").value.trim(),
            password: document.getElementById("password").value,
        });
        // login สำเร็จ -> server ตั้ง session ให้แล้ว ไปหน้า home ได้เลย
        window.location.href = "/home.html";
    } catch (error) {
        showMessage(error.message, "error");
        button.disabled = false;
    }
});
