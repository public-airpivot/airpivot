(function () {
  var STORAGE_KEY = "adminLoginSavedId";

  var form = document.getElementById("adminLoginForm");
  var idInput = document.getElementById("username");
  var remember = document.getElementById("rememberId");

  if (!form || !idInput || !remember) return;

  try {
    var saved = localStorage.getItem(STORAGE_KEY);
    if (saved) {
      idInput.value = saved;
      remember.checked = true;
    }
  } catch (e) {}

  form.addEventListener("submit", function () {
    try {
      if (remember.checked) {
        localStorage.setItem(STORAGE_KEY, idInput.value.trim());
      } else {
        localStorage.removeItem(STORAGE_KEY);
      }
    } catch (err) {}
  });
})();
