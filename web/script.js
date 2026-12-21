let secretKey = "";

function byId(id) {
  return document.getElementById(id);
}

// Show success or error banner
function showMsg(text, isError) {
  let box = byId("msg");
  box.textContent = text;
  box.className = isError ? "msg err" : "msg";
}

// Switch tabs
function showTab(name, btn) {
  byId("msg").className = "msg hide";
  byId("loginTab").className = "hide";
  byId("registerTab").className = "hide";
  byId("usersTab").className = "hide";

  let tabs = document.querySelectorAll(".tab");
  for (let i = 0; i < tabs.length; i++) tabs[i].className = "tab";

  byId(name + "Tab").className = "";
  btn.className = "tab on";

  if (name === "register") loadKey();
  if (name === "users") loadUsers();
}

// Get a new 2FA secret key from Java
async function loadKey() {
  let res = await fetch("/api/key");
  secretKey = await res.text();
  byId("rKey").textContent = secretKey.match(/.{1,4}/g).join(" ");
}

// Copy key to clipboard
function copyKey() {
  navigator.clipboard.writeText(secretKey);
  showMsg("Key copied! Paste it in Google Authenticator.", false);
}

// Send POST form to Java
async function sendForm(url, data) {
  let res = await fetch(url, {
    method: "POST",
    body: new URLSearchParams(data)
  });
  return await res.text();
}

// Handle Register
async function doRegister(e) {
  e.preventDefault();
  let reply = await sendForm("/api/register", {
    email: byId("rEmail").value,
    pass: byId("rPass").value,
    key: secretKey,
    code: byId("rCode").value
  });

  if (reply === "OK") {
    byId("registerTab").reset();
    showTab("login", document.querySelector(".tab"));
    showMsg("Account created! You can now login.", false);
  } else {
    showMsg(reply.replace("ERR:", ""), true);
  }
}

// Handle Login
async function doLogin(e) {
  e.preventDefault();
  let email = byId("lEmail").value;
  let reply = await sendForm("/api/login", {
    email: email,
    pass: byId("lPass").value,
    code: byId("lCode").value
  });

  if (reply === "OK") {
    byId("msg").className = "msg hide";
    byId("dashEmail").textContent = email;
    byId("dashTime").textContent = new Date().toLocaleTimeString();
    byId("authCard").className = "card hide";
    byId("dashCard").className = "card";
    byId("loginTab").reset();
  } else {
    showMsg(reply.replace("ERR:", ""), true);
  }
}

// Load users list
async function loadUsers() {
  let text = await (await fetch("/api/users")).text();
  let tbody = byId("userList");

  if (text === "") {
    tbody.innerHTML = "<tr><td colspan='3'>No users yet</td></tr>";
    return;
  }

  let emails = text.split("\n");
  let html = "";
  for (let i = 0; i < emails.length; i++) {
    html += "<tr><td>" + (i + 1) + "</td><td>" + emails[i] + "</td><td>ON</td></tr>";
  }
  tbody.innerHTML = html;
}

// Logout
function logout() {
  byId("dashCard").className = "card hide";
  byId("authCard").className = "card";
  showMsg("Logged out.", false);
}

// Show live 30-second countdown
setInterval(function () {
  let left = 30 - (Math.floor(Date.now() / 1000) % 30);
  let labels = document.querySelectorAll(".timer");
  for (let i = 0; i < labels.length; i++) {
    labels[i].textContent = "resets in " + left + "s";
  }
}, 500);