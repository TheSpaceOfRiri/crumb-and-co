/* Crumb & Co. — Menu page: working category filters over the product API. */
(function () {
  "use strict";

  var grid, emptyState, errorState, status, buttons;
  var currentCategory = "all";

  function render(products) {
    status.textContent = products.length === 1
      ? "Showing 1 item"
      : "Showing " + products.length + " items";
    if (products.length === 0) {
      grid.innerHTML = "";
      grid.style.display = "none";
      emptyState.style.display = "block";
      return;
    }
    emptyState.style.display = "none";
    grid.style.display = "";
    grid.innerHTML = products.map(window.CrumbProducts.cardHtml).join("");
  }

  function load(category) {
    currentCategory = category;
    errorState.style.display = "none";
    status.textContent = "Loading menu…";
    var params = category === "all" ? {} : { category: category };
    window.CrumbProducts.fetchProducts(params)
      .then(render)
      .catch(function () {
        grid.innerHTML = "";
        grid.style.display = "none";
        emptyState.style.display = "none";
        errorState.style.display = "block";
        status.textContent = "";
      });
  }

  document.addEventListener("DOMContentLoaded", function () {
    grid = document.getElementById("productGrid");
    emptyState = document.getElementById("emptyState");
    errorState = document.getElementById("errorState");
    status = document.getElementById("menuStatus");
    buttons = document.querySelectorAll(".filter-btn");
    if (!grid) { return; }

    buttons.forEach(function (btn) {
      btn.addEventListener("click", function () {
        buttons.forEach(function (b) {
          b.classList.remove("active");
          b.setAttribute("aria-pressed", "false");
        });
        btn.classList.add("active");
        btn.setAttribute("aria-pressed", "true");
        load(btn.getAttribute("data-category"));
      });
    });

    var retry = document.getElementById("retryMenu");
    if (retry) {
      retry.addEventListener("click", function () { load(currentCategory); });
    }

    var params = new URLSearchParams(window.location.search);
    var initial = params.get("category");
    var matched = false;
    if (initial) {
      buttons.forEach(function (btn) {
        if (btn.getAttribute("data-category") === initial.toUpperCase()) {
          btn.classList.add("active");
          btn.setAttribute("aria-pressed", "true");
          matched = true;
        } else {
          btn.classList.remove("active");
          btn.setAttribute("aria-pressed", "false");
        }
      });
    }
    load(matched ? initial.toUpperCase() : "all");
  });
})();
