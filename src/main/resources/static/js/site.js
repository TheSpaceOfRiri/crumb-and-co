/* Crumb & Co. — shared site behaviour.
   Business details come from GET /api/config (single source of truth in
   application.yml). The fallbacks below only keep links usable if that
   request fails; they mirror the demo values in application.yml. */
(function () {
  "use strict";

  var FALLBACK = {
    businessName: "Crumb & Co.",
    phoneDisplay: "+880 1700-000000",
    whatsappNumber: "8801700000000",
    email: "hello@crumbandco.example",
    address: "House 12, Road 5, Banani, Dhaka 1213, Bangladesh",
    mapEmbedUrl: "https://maps.google.com/maps?q=Banani%2C%20Dhaka%2C%20Bangladesh&output=embed",
    directionsUrl: "https://www.google.com/maps/search/?api=1&query=Banani%2C%20Dhaka%2C%20Bangladesh",
    facebookUrl: "https://www.facebook.com/crumbandco",
    instagramUrl: "https://www.instagram.com/crumbandco",
    hours: ["Saturday – Thursday: 8:00 AM – 9:00 PM", "Friday: 3:00 PM – 9:00 PM"]
  };

  var WA_MESSAGES = {
    general: "Hello Crumb & Co.! I have a question about your bakery.",
    customCake: "Hello Crumb & Co.! I would like to order a custom celebration cake. Could you please share flavours, sizes and prices?",
    order: "Hello Crumb & Co.! I would like to place an order. Could you please help me?"
  };

  var WHATSAPP_SVG = '<svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M17.5 14.4c-.3-.15-1.76-.87-2.03-.97-.27-.1-.47-.15-.67.15-.2.3-.77.97-.94 1.17-.17.2-.35.22-.65.07-.3-.15-1.26-.46-2.4-1.48-.89-.79-1.48-1.77-1.66-2.07-.17-.3-.02-.46.13-.61.13-.13.3-.35.45-.52.15-.17.2-.3.3-.5.1-.2.05-.37-.02-.52-.07-.15-.67-1.62-.92-2.22-.24-.58-.49-.5-.67-.51h-.57c-.2 0-.52.07-.79.37-.27.3-1.04 1.02-1.04 2.5s1.07 2.9 1.22 3.1c.15.2 2.11 3.22 5.1 4.51.71.31 1.27.49 1.7.63.72.23 1.37.2 1.88.12.57-.09 1.76-.72 2.01-1.42.25-.7.25-1.3.17-1.42-.07-.12-.27-.2-.57-.35zM12.04 2C6.56 2 2.1 6.45 2.1 11.93c0 1.75.46 3.46 1.33 4.97L2 22l5.24-1.37a9.9 9.9 0 0 0 4.8 1.22h.01c5.47 0 9.93-4.45 9.93-9.93C21.97 6.45 17.51 2 12.04 2zm0 18.06h-.01a8.1 8.1 0 0 1-4.13-1.13l-.3-.18-3.07.8.82-2.99-.19-.31a8.1 8.1 0 0 1-1.24-4.32c0-4.49 3.65-8.14 8.14-8.14 2.17 0 4.22.85 5.75 2.39a8.08 8.08 0 0 1 2.38 5.76c0 4.49-3.66 8.12-8.15 8.12z"/></svg>';

  function whatsappLink(number, message) {
    return "https://wa.me/" + number + "?text=" + encodeURIComponent(message);
  }

  function applyConfig(config) {
    window.CrumbConfig = config;

    document.querySelectorAll("[data-whatsapp]").forEach(function (el) {
      var kind = el.getAttribute("data-whatsapp") || "general";
      el.setAttribute("href", whatsappLink(config.whatsappNumber, WA_MESSAGES[kind] || WA_MESSAGES.general));
      el.setAttribute("target", "_blank");
      el.setAttribute("rel", "noopener");
    });

    document.querySelectorAll("[data-bind]").forEach(function (el) {
      var key = el.getAttribute("data-bind");
      if (config[key]) { el.textContent = config[key]; }
    });

    document.querySelectorAll("[data-mailto]").forEach(function (el) {
      el.setAttribute("href", "mailto:" + config.email);
    });
    document.querySelectorAll("[data-tel]").forEach(function (el) {
      el.setAttribute("href", "tel:+" + config.whatsappNumber);
    });
    document.querySelectorAll("[data-directions]").forEach(function (el) {
      el.setAttribute("href", config.directionsUrl);
      el.setAttribute("target", "_blank");
      el.setAttribute("rel", "noopener");
    });
    document.querySelectorAll("[data-social='facebook']").forEach(function (el) {
      el.setAttribute("href", config.facebookUrl);
    });
    document.querySelectorAll("[data-social='instagram']").forEach(function (el) {
      el.setAttribute("href", config.instagramUrl);
    });

    var mapFrame = document.getElementById("mapFrame");
    if (mapFrame && config.mapEmbedUrl) { mapFrame.setAttribute("src", config.mapEmbedUrl); }

    document.querySelectorAll("[data-hours-list]").forEach(function (list) {
      list.innerHTML = "";
      (config.hours || []).forEach(function (line) {
        var parts = line.split(":");
        var li = document.createElement("li");
        var day = document.createElement("span");
        day.className = "day";
        day.textContent = parts[0].trim();
        var time = document.createElement("span");
        time.textContent = parts.slice(1).join(":").trim();
        li.appendChild(day);
        li.appendChild(time);
        list.appendChild(li);
      });
    });

    addWhatsAppFloat(config);
    document.dispatchEvent(new CustomEvent("crumb:config-ready", { detail: config }));
  }

  function addWhatsAppFloat(config) {
    if (document.querySelector(".whatsapp-float")) { return; }
    var a = document.createElement("a");
    a.className = "whatsapp-float";
    a.href = whatsappLink(config.whatsappNumber, WA_MESSAGES.general);
    a.target = "_blank";
    a.rel = "noopener";
    a.setAttribute("aria-label", "Chat with Crumb & Co. on WhatsApp");
    a.innerHTML = WHATSAPP_SVG;
    document.body.appendChild(a);
  }

  function initNav() {
    var toggle = document.querySelector(".nav-toggle");
    var nav = document.getElementById("mainNav");
    if (toggle && nav) {
      toggle.addEventListener("click", function () {
        var open = nav.classList.toggle("open");
        toggle.setAttribute("aria-expanded", open ? "true" : "false");
      });
      nav.querySelectorAll("a").forEach(function (link) {
        link.addEventListener("click", function () {
          nav.classList.remove("open");
          toggle.setAttribute("aria-expanded", "false");
        });
      });
    }
    var path = window.location.pathname.replace(/\/$/, "") || "/";
    document.querySelectorAll(".main-nav a").forEach(function (link) {
      var href = link.getAttribute("href");
      if (href === path || (path === "/" && href === "/")) {
        link.classList.add("active");
        link.setAttribute("aria-current", "page");
      }
    });
  }

  function initReveal() {
    var items = document.querySelectorAll(".reveal");
    if (!("IntersectionObserver" in window)) {
      items.forEach(function (el) { el.classList.add("visible"); });
      return;
    }
    var observer = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add("visible");
          observer.unobserve(entry.target);
        }
      });
    }, { threshold: 0.12 });
    items.forEach(function (el) { observer.observe(el); });
  }

  function initYear() {
    document.querySelectorAll("[data-year]").forEach(function (el) {
      el.textContent = new Date().getFullYear();
    });
  }

  window.CrumbSite = {
    whatsappLink: whatsappLink,
    messages: WA_MESSAGES,
    whatsappSvg: WHATSAPP_SVG,
    fallback: FALLBACK
  };

  document.addEventListener("DOMContentLoaded", function () {
    initNav();
    initReveal();
    initYear();
    fetch("/api/config")
      .then(function (res) { if (!res.ok) { throw new Error("config failed"); } return res.json(); })
      .then(applyConfig)
      .catch(function () { applyConfig(FALLBACK); });
  });
})();
