/**
 * Centre de téléchargements — comportements de la page.
 *
 *  • recherche instantanée, limitée à la catégorie affichée ;
 *  • compteur de résultats et état « aucun résultat » ;
 *  • réinitialisation de la recherche au changement d’onglet ;
 *  • retour visuel au clic sur « Télécharger ».
 *
 * Aucune dépendance externe : le fichier est servi par le portail.
 */
(function () {
  "use strict";

  var ROOT_SELECTOR = "[data-dl-root]";
  var ACTIVE_PANEL_SELECTOR = ".ui-tabs-panel:not(.ui-helper-hidden)";

  function normalize(value) {
    var text = (value == null ? "" : String(value)).toLowerCase();

    if (text.normalize) {
      text = text.normalize("NFD");
    }

    return text
      .replace(/[\u0300-\u036f\u064b-\u065f\u0670]/g, "")
      .replace(/[\u0623\u0625\u0622]/g, "\u0627")
      .replace(/\u0649/g, "\u064a")
      .replace(/\u0629/g, "\u0647")
      .replace(/\u0640/g, "")
      .replace(/\s+/g, " ")
      .trim();
  }

  function closest(element, selector) {
    var node = element;

    while (node && node.nodeType === 1) {
      if (node.matches && node.matches(selector)) {
        return node;
      }
      if (node.msMatchesSelector && node.msMatchesSelector(selector)) {
        return node;
      }
      node = node.parentNode;
    }

    return null;
  }

  function isEditable(element) {
    if (!element || element.nodeType !== 1) {
      return false;
    }

    var tag = element.tagName;
    return tag === "INPUT" || tag === "TEXTAREA" || tag === "SELECT" ||
      element.isContentEditable === true;
  }

  function countLabel(root, total, filtering) {
    var one = filtering ? "data-dl-msg-result-one" : "data-dl-msg-shown-one";
    var many = filtering ? "data-dl-msg-result-many" : "data-dl-msg-shown-many";
    var template = root.getAttribute(total === 1 ? one : many);

    if (!template) {
      template = filtering
        ? (total === 1 ? "{0} résultat" : "{0} résultats")
        : (total === 1 ? "{0} document affiché" : "{0} documents affichés");
    }

    return template.replace("{0}", String(total));
  }

  function init(root) {
    if (root.getAttribute("data-dl-ready") === "true") {
      return;
    }

    var input = root.querySelector("[data-dl-search]");
    var clear = root.querySelector("[data-dl-clear]");
    var countText = root.querySelector("[data-dl-count-text]");
    var live = root.querySelector("[data-dl-live]");
    var panels = root.querySelector(".ui-tabs-panels");
    var nav = root.querySelector(".ui-tabs-nav");

    if (!input || !countText) {
      return;
    }

    root.setAttribute("data-dl-ready", "true");

    var preparingLabel = root.getAttribute("data-dl-msg-preparing") || "Préparation…";

    var liveTimer = null;
    var syncTimer = null;
    var lastAnnouncement = "";

    function activePanel() {
      var candidates = root.querySelectorAll(ACTIVE_PANEL_SELECTOR);
      var i;

      for (i = 0; i < candidates.length; i++) {
        if (candidates[i].querySelector("[data-dl-panel]")) {
          return candidates[i];
        }
      }

      return null;
    }

    function sync() {
      var panel = activePanel();
      if (!panel) {
        return;
      }

      var query = normalize(input.value);
      var filtering = query.length > 0;
      var rows = panel.querySelectorAll("[data-dl-file]");
      var hits = 0;
      var i;
      var row;
      var match;

      for (i = 0; i < rows.length; i++) {
        row = rows[i];
        match = !filtering || normalize(row.getAttribute("data-search")).indexOf(query) !== -1;
        row.hidden = !match;
        if (match) {
          hits += 1;
        }
      }

      var empty = panel.querySelector("[data-dl-noresult]");
      if (empty) {
        empty.hidden = !(filtering && hits === 0);
      }

      if (clear) {
        clear.hidden = !filtering;
      }

      var text = countLabel(root, hits, filtering);
      countText.textContent = text;

      if (live && text !== lastAnnouncement) {
        lastAnnouncement = text;
        window.clearTimeout(liveTimer);
        liveTimer = window.setTimeout(function () {
          live.textContent = text;
        }, 400);
      }
    }

    function scheduleSync(delay) {
      window.clearTimeout(syncTimer);
      syncTimer = window.setTimeout(sync, delay || 50);
    }

    function resetSearch() {
      if (!input.value) {
        return;
      }

      input.value = "";
      if (clear) {
        clear.hidden = true;
      }
      scheduleSync(60);
    }

    function clearSearch() {
      input.value = "";
      sync();
      input.focus();
    }

    input.addEventListener("input", sync);
    input.addEventListener("search", sync);

    input.addEventListener("keydown", function (event) {
      if (event.key === "Escape" && input.value) {
        event.preventDefault();
        clearSearch();
      }
    });

    if (clear) {
      clear.addEventListener("click", clearSearch);
    }

    document.addEventListener("keydown", function (event) {
      if (event.defaultPrevented || event.ctrlKey || event.metaKey || event.altKey) {
        return;
      }
      if (event.key !== "/" || isEditable(event.target) || isEditable(document.activeElement)) {
        return;
      }
      if (!root.getClientRects().length) {
        return;
      }

      event.preventDefault();
      input.focus();
      input.select();
    });

    /* Le contenu des onglets est chargé à la demande : on recompte
       dès qu’un panneau est remplacé par PrimeFaces. */
    if (panels && window.MutationObserver) {
      new window.MutationObserver(function () {
        scheduleSync(60);
      }).observe(panels, { childList: true, subtree: true });
    }

    /* Changement d’onglet, y compris au clavier : la recherche est
       volontairement limitée à la catégorie affichée. */
    if (nav && window.MutationObserver) {
      var lastIndex = activeIndex(nav);

      new window.MutationObserver(function () {
        var index = activeIndex(nav);
        if (index !== lastIndex) {
          lastIndex = index;
          resetSearch();
          scheduleSync(160);
        }
      }).observe(nav, {
        subtree: true,
        attributes: true,
        attributeFilter: ["class", "aria-selected"]
      });
    }

    /* Retour visuel pendant la préparation du fichier. */
    root.addEventListener("click", function (event) {
      var button = closest(event.target, ".dl-btn");
      if (!button || !root.contains(button) || button.classList.contains("is-preparing")) {
        return;
      }

      var label = button.querySelector("[data-dl-label]");
      if (!label) {
        return;
      }

      if (!button.getAttribute("data-dl-original-label")) {
        button.setAttribute("data-dl-original-label", label.textContent);
      }

      button.classList.add("is-preparing");
      button.setAttribute("aria-busy", "true");
      label.textContent = preparingLabel;

      window.setTimeout(function () {
        restoreButton(button);
      }, 8000);
    });

    window.addEventListener("pageshow", function () {
      var preparing = root.querySelectorAll(".dl-btn.is-preparing");
      var i;

      for (i = 0; i < preparing.length; i++) {
        restoreButton(preparing[i]);
      }
    });

    function restoreButton(button) {
      var label = button.querySelector("[data-dl-label]");
      var original = button.getAttribute("data-dl-original-label");

      button.classList.remove("is-preparing");
      button.removeAttribute("aria-busy");

      if (label && original) {
        label.textContent = original;
      }
    }

    sync();
  }

  function activeIndex(nav) {
    var items = nav.querySelectorAll("li.ui-tabs-header");
    var i;

    for (i = 0; i < items.length; i++) {
      if (items[i].classList.contains("ui-state-active")) {
        return i;
      }
    }

    return -1;
  }

  function boot() {
    var roots = document.querySelectorAll(ROOT_SELECTOR);
    var i;

    for (i = 0; i < roots.length; i++) {
      init(roots[i]);
    }
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", boot);
  } else {
    boot();
  }
})();
