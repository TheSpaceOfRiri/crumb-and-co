/* Crumb & Co. — Home page: featured products from the API. */
(function () {
  "use strict";

  document.addEventListener("DOMContentLoaded", function () {
    var grid = document.getElementById("featuredGrid");
    var note = document.getElementById("featuredNote");
    if (!grid) { return; }

    window.CrumbProducts.fetchProducts({ featured: "true" })
      .then(function (products) {
        if (!products.length) {
          note.textContent = "Our featured bakes will appear here soon. Please visit the menu page.";
          return;
        }
        grid.innerHTML = products.slice(0, 4).map(window.CrumbProducts.cardHtml).join("");
        note.textContent = "";
      })
      .catch(function () {
        note.innerHTML = 'We could not load featured products right now. ' +
          '<a href="/menu">Visit the menu page</a> or message us on WhatsApp.';
      });
  });
})();
