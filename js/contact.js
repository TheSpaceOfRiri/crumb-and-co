/* Crumb & Co. — Contact form: client validation + real backend submission.
   Success is only shown after the backend confirms the message was saved
   (HTTP 201 with a reference id). */
(function () {
  "use strict";

  var EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  var PHONE_RE = /^[+0-9][0-9\s-]{6,19}$/;

  function fieldWrap(input) {
    return input.closest(".field");
  }

  function setError(input, message) {
    var wrap = fieldWrap(input);
    if (!wrap) { return; }
    wrap.classList.add("has-error");
    var slot = wrap.querySelector(".field-error");
    if (slot) { slot.textContent = message; }
    input.setAttribute("aria-invalid", "true");
  }

  function clearError(input) {
    var wrap = fieldWrap(input);
    if (!wrap) { return; }
    wrap.classList.remove("has-error");
    input.removeAttribute("aria-invalid");
  }

  function validate(form) {
    var valid = true;
    var name = form.fullName;
    var email = form.email;
    var phone = form.phone;
    var subject = form.subject;
    var message = form.message;

    [name, email, phone, subject, message].forEach(clearError);

    if (name.value.trim().length < 2) {
      setError(name, "Please enter your full name (at least 2 characters).");
      valid = false;
    }
    if (!EMAIL_RE.test(email.value.trim())) {
      setError(email, "Please enter a valid email address.");
      valid = false;
    }
    if (phone.value.trim() !== "" && !PHONE_RE.test(phone.value.trim())) {
      setError(phone, "Please enter a valid phone number, or leave it empty.");
      valid = false;
    }
    if (subject.value.trim().length < 3) {
      setError(subject, "Please enter a subject (at least 3 characters).");
      valid = false;
    }
    if (message.value.trim().length < 10) {
      setError(message, "Please write a message of at least 10 characters.");
      valid = false;
    }
    return valid;
  }

  function showAlert(kind, html) {
    var alert = document.getElementById("formAlert");
    alert.className = "form-alert " + kind;
    alert.innerHTML = html;
    alert.scrollIntoView({ behavior: "smooth", block: "nearest" });
  }

  document.addEventListener("DOMContentLoaded", function () {
    var form = document.getElementById("contactForm");
    if (!form) { return; }
    var submitBtn = document.getElementById("contactSubmit");

    form.querySelectorAll("input, textarea").forEach(function (input) {
      input.addEventListener("input", function () { clearError(input); });
    });

    form.addEventListener("submit", function (event) {
      event.preventDefault();
      if (!validate(form)) {
        showAlert("error", "Please fix the highlighted fields and try again.");
        return;
      }

      showAlert("error",
        "This GitHub Pages preview cannot save messages. Please contact us on WhatsApp, or use the full project backend to send this form.");
      return;

      var payload = {
        fullName: form.fullName.value.trim(),
        email: form.email.value.trim(),
        phone: form.phone.value.trim(),
        subject: form.subject.value.trim(),
        message: form.message.value.trim()
      };

      fetch("/api/contact", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      })
        .then(function (res) {
          return res.json().catch(function () { return {}; }).then(function (body) {
            return { ok: res.ok, status: res.status, body: body };
          });
        })
        .then(function (result) {
          if (result.ok && result.body.referenceId) {
            showAlert("success",
              "<strong>Message sent successfully.</strong> Thank you, " +
              window.CrumbProducts.escapeHtml(payload.fullName) +
              ". Your reference number is <strong>#" + result.body.referenceId +
              "</strong>. We will reply to your email soon.");
            form.reset();
            return;
          }
          if (result.status === 400 && result.body.fieldErrors) {
            Object.keys(result.body.fieldErrors).forEach(function (field) {
              if (form[field]) { setError(form[field], result.body.fieldErrors[field]); }
            });
            showAlert("error", "Please fix the highlighted fields and try again.");
            return;
          }
          showAlert("error",
            "Sorry, your message could not be sent. Please try again, or contact us on WhatsApp.");
        })
        .catch(function () {
          showAlert("error",
            "Sorry, we could not reach the server. Please check your connection and try again, or contact us on WhatsApp.");
        })
        .finally(function () {
          submitBtn.disabled = false;
          submitBtn.classList.remove("loading");
          submitBtn.querySelector(".btn-label").textContent = "Send Message";
        });
    });
  });
})();
