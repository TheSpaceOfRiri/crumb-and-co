/* Crumb & Co. — product catalogue helpers shared by Home and Menu. */
(function () {
  "use strict";

  function escapeHtml(value) {
    return String(value == null ? "" : value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function badgeClass(availability) {
    if (availability === "LIMITED") { return "badge-limited"; }
    if (availability === "SOLD_OUT") { return "badge-soldout"; }
    return "badge-available";
  }

  function productWhatsAppLink(product) {
    var number = (window.CrumbConfig && window.CrumbConfig.whatsappNumber) || window.CrumbSite.fallback.whatsappNumber;
    var message;
    if (product.availability === "SOLD_OUT") {
      message = "Hello Crumb & Co.! I saw the " + product.name + " (৳" + product.priceTaka +
        ") is sold out today. When will it be available again?";
    } else {
      message = "Hello Crumb & Co.! I would like to ask about the " + product.name +
        " (৳" + product.priceTaka + "). Is it available today?";
    }
    return window.CrumbSite.whatsappLink(number, message);
  }

  function cardHtml(product) {
    return '' +
      '<article class="product-card">' +
        '<img src="' + escapeHtml(product.imageUrl) + '" alt="' + escapeHtml(product.name) + ' at Crumb &amp; Co." loading="lazy">' +
        '<div class="product-body">' +
          '<h3>' + escapeHtml(product.name) + '</h3>' +
          '<p>' + escapeHtml(product.description) + '</p>' +
          '<div class="product-meta">' +
            '<span class="price">৳' + escapeHtml(product.priceTaka) + '</span>' +
            '<span class="badge ' + badgeClass(product.availability) + '">' + escapeHtml(product.availabilityLabel) + '</span>' +
          '</div>' +
          '<a class="btn btn-whatsapp" href="' + productWhatsAppLink(product) + '" target="_blank" rel="noopener">' +
            window.CrumbSite.whatsappSvg + 'Ask on WhatsApp</a>' +
        '</div>' +
      '</article>';
  }

  function fetchProducts(params) {
    return fetch("products-data.json")
      .then(function (res) {
        if (!res.ok) { throw new Error("Could not load products (HTTP " + res.status + ")"); }
        return res.json();
      })
      .then(function (all) {
        var result = all;
        if (params && params.featured === "true") {
          result = result.filter(function (p) { return p.featured === true; });
        }
        if (params && params.category) {
          var wanted = String(params.category).toUpperCase();
          result = result.filter(function (p) { return p.category === wanted; });
        }
        return result;
      });
  }

  window.CrumbProducts = {
    cardHtml: cardHtml,
    fetchProducts: fetchProducts,
    escapeHtml: escapeHtml
  };
})();
