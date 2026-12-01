/* CrumbBot — AI assistant widget.
   Sends messages to POST /api/chat, where the backend calls the LLM with
   the bakery knowledge base. History is kept for this browser session. */
(function () {
  "use strict";

  var STORAGE_KEY = "crumbbot-history";
  var history = [];
  var panel, messagesEl, form, input, sendBtn, toggleBtn;
  var welcomed = false;

  var CHAT_SVG = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"/></svg>';
  var SEND_SVG = '<svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M3.4 20.4 21.85 12 3.4 3.6l-.01 6.53L14 12 3.39 13.87z"/></svg>';

  var SUGGESTIONS = [
    "What are your opening hours?",
    "Do you make custom birthday cakes?",
    "How much is the sourdough bread?",
    "Where are you located?"
  ];

  function whatsappNumber() {
    return (window.CrumbConfig && window.CrumbConfig.whatsappNumber) || window.CrumbSite.fallback.whatsappNumber;
  }

  function loadHistory() {
    try {
      var saved = sessionStorage.getItem(STORAGE_KEY);
      if (saved) { history = JSON.parse(saved) || []; }
    } catch (e) { history = []; }
  }

  function saveHistory() {
    try { sessionStorage.setItem(STORAGE_KEY, JSON.stringify(history.slice(-20))); } catch (e) { /* ignore */ }
  }

  function scrollToBottom() {
    messagesEl.scrollTop = messagesEl.scrollHeight;
  }

  function addMessage(role, text, isError) {
    var div = document.createElement("div");
    div.className = "chat-msg " + (isError ? "error" : role === "user" ? "user" : "bot");
    div.textContent = text;
    if (isError) {
      var link = document.createElement("a");
      link.className = "chat-wa-link";
      link.href = window.CrumbSite.whatsappLink(whatsappNumber(), window.CrumbSite.messages.general);
      link.target = "_blank";
      link.rel = "noopener";
      link.textContent = "Continue on WhatsApp →";
      div.appendChild(document.createElement("br"));
      div.appendChild(link);
    }
    messagesEl.appendChild(div);
    scrollToBottom();
    return div;
  }

  function showTyping() {
    var div = document.createElement("div");
    div.className = "chat-typing";
    div.id = "chatTyping";
    div.setAttribute("aria-label", "CrumbBot is typing");
    div.innerHTML = "<span></span><span></span><span></span>";
    messagesEl.appendChild(div);
    scrollToBottom();
  }

  function hideTyping() {
    var div = document.getElementById("chatTyping");
    if (div) { div.remove(); }
  }

  function sendMessage(text) {
    var message = text.trim();
    if (!message) { return; }
    addMessage("user", message);
    history.push({ role: "user", content: message });
    saveHistory();
    input.value = "";
    sendBtn.disabled = true;
    showTyping();

    fetch("/api/chat", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ message: message, history: history.slice(0, -1) })
    })
      .then(function (res) {
        return res.json().catch(function () { return {}; }).then(function (body) {
          return { ok: res.ok, body: body };
        });
      })
      .then(function (result) {
        hideTyping();
        if (result.ok && result.body.reply) {
          addMessage("assistant", result.body.reply);
          history.push({ role: "assistant", content: result.body.reply });
          saveHistory();
        } else {
          addMessage("assistant",
            result.body.message || "Sorry, I could not answer just now. Please try again, or message us on WhatsApp.",
            true);
        }
      })
      .catch(function () {
        hideTyping();
        addMessage("assistant",
          "Sorry, I could not reach the bakery server. Please try again, or message us on WhatsApp.", true);
      })
      .finally(function () {
        sendBtn.disabled = false;
        input.focus();
      });
  }

  function buildWidget() {
    toggleBtn = document.createElement("button");
    toggleBtn.className = "chatbot-float";
    toggleBtn.type = "button";
    toggleBtn.setAttribute("aria-label", "Open CrumbBot chat assistant");
    toggleBtn.setAttribute("aria-expanded", "false");
    toggleBtn.innerHTML = CHAT_SVG + "<span>Ask CrumbBot</span>";

    panel = document.createElement("section");
    panel.className = "chatbot-panel";
    panel.setAttribute("aria-label", "CrumbBot chat");
    panel.innerHTML =
      '<div class="chatbot-header">' +
        '<div class="chatbot-title">' +
          '<div class="chatbot-avatar" aria-hidden="true">C</div>' +
          '<div><strong>CrumbBot</strong><span>Crumb &amp; Co. assistant</span></div>' +
        '</div>' +
        '<button class="chatbot-close" type="button" aria-label="Close chat">&times;</button>' +
      '</div>' +
      '<div class="chatbot-messages" aria-live="polite"></div>' +
      '<div class="chat-suggestions"></div>' +
      '<form class="chatbot-form">' +
        '<input type="text" placeholder="Ask about our menu, cakes, hours…" aria-label="Type your message" maxlength="1000" autocomplete="off">' +
        '<button class="chatbot-send" type="submit" aria-label="Send message">' + SEND_SVG + '</button>' +
      '</form>' +
      '<a class="chatbot-handoff" target="_blank" rel="noopener">Prefer a human? Chat on WhatsApp</a>';

    document.body.appendChild(toggleBtn);
    document.body.appendChild(panel);

    messagesEl = panel.querySelector(".chatbot-messages");
    form = panel.querySelector(".chatbot-form");
    input = panel.querySelector("input");
    sendBtn = panel.querySelector(".chatbot-send");

    var handoff = panel.querySelector(".chatbot-handoff");
    handoff.href = window.CrumbSite.whatsappLink(whatsappNumber(), window.CrumbSite.messages.general);
    document.addEventListener("crumb:config-ready", function () {
      handoff.href = window.CrumbSite.whatsappLink(whatsappNumber(), window.CrumbSite.messages.general);
    });

    var suggestions = panel.querySelector(".chat-suggestions");
    SUGGESTIONS.forEach(function (text) {
      var chip = document.createElement("button");
      chip.type = "button";
      chip.className = "chat-chip";
      chip.textContent = text;
      chip.addEventListener("click", function () { sendMessage(text); });
      suggestions.appendChild(chip);
    });

    toggleBtn.addEventListener("click", function () {
      var open = panel.classList.toggle("open");
      toggleBtn.setAttribute("aria-expanded", open ? "true" : "false");
      if (open) {
        if (!welcomed) {
          welcomed = true;
          if (history.length === 0) {
            addMessage("assistant",
              "Hello! I am CrumbBot, your Crumb & Co. assistant. Ask me about our breads, cakes, prices, custom cakes, or opening hours.");
          } else {
            history.forEach(function (turn) { addMessage(turn.role, turn.content); });
          }
        }
        input.focus();
      }
    });

    panel.querySelector(".chatbot-close").addEventListener("click", function () {
      panel.classList.remove("open");
      toggleBtn.setAttribute("aria-expanded", "false");
      toggleBtn.focus();
    });

    form.addEventListener("submit", function (event) {
      event.preventDefault();
      sendMessage(input.value);
    });
  }

  document.addEventListener("DOMContentLoaded", function () {
    loadHistory();
    buildWidget();
  });
})();
