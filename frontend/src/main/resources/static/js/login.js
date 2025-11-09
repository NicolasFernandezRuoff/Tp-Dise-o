const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");
const showRegister = document.getElementById("showRegister");
const showLogin = document.getElementById("showLogin");

// Mostrar registro y ocultar login
showRegister.addEventListener("click", (e) => {
  e.preventDefault();
  loginForm.style.display = "none";
  registerForm.style.display = "block";
});

// Mostrar login y ocultar registro
showLogin.addEventListener("click", (e) => {
  e.preventDefault();
  registerForm.style.display = "none";
  loginForm.style.display = "block";
});

document.getElementById('registerForm').addEventListener('submit', function (event) {
  const password = document.getElementById('registerPassword').value;
  const confirm = document.getElementById('registerConfirm').value;
  const errorMsg = document.getElementById('passwordError');

  if (password !== confirm) {
    event.preventDefault();
    errorMsg.style.display = 'block';
  } else {
    errorMsg.style.display = 'none';
  }
});