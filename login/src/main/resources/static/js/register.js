const registerForm = document.getElementById("register-form");

registerForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const button = registerForm.querySelector("button");
    button.disabled = true;

    try {
        await callApi("POST", "/api/auth/register", {
            displayName: document.getElementById("displayName").value.trim(),
            username: document.getElementById("username").value.trim(),
            password: document.getElementById("password").value,
        });
        showMessage("สมัครสำเร็จ! กำลังไปหน้าเข้าสู่ระบบ...", "success");
        setTimeout(() => (window.location.href = "/index.html"), 1200);
    } catch (error) {
        showMessage(error.message, "error");
        button.disabled = false;
    }
});
