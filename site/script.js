(() => {
  "use strict";

  document.documentElement.classList.add("js-enabled");

  const filterButtons = Array.from(document.querySelectorAll("[data-filter]"));
  const galleryGroups = Array.from(document.querySelectorAll("[data-gallery-group]"));
  const evidenceButtons = Array.from(document.querySelectorAll(".evidence-open"));
  const searchInput = document.querySelector("#gallery-search");
  const searchClear = document.querySelector("[data-search-clear]");
  const galleryCount = document.querySelector("#gallery-count");
  const galleryEmpty = document.querySelector("#gallery-empty");
  const resetGallery = document.querySelector("[data-reset-gallery]");
  const dialog = document.querySelector("#image-viewer");
  const viewerImage = document.querySelector("#viewer-image");
  const viewerTitle = document.querySelector("#viewer-title");
  const viewerCaption = document.querySelector("#viewer-caption");
  const viewerCount = document.querySelector("#viewer-count");
  const viewerOriginal = document.querySelector("#viewer-original");
  const closeButton = document.querySelector(".viewer-close");
  const previousButton = document.querySelector("[data-viewer-prev]");
  const nextButton = document.querySelector("[data-viewer-next]");
  const menuToggle = document.querySelector(".menu-toggle");
  const mainNav = document.querySelector("#primary-nav");
  const readingProgress = document.querySelector("#reading-progress");
  const readingProgressFill = readingProgress?.querySelector("span");
  const backToTop = document.querySelector(".back-to-top");
  const copyStatus = document.querySelector("#copy-status");
  let currentIndex = 0;
  let lastTrigger = null;
  let activeFilter = "all";
  let copyStatusTimer;
  let maxScroll = 0;
  let scrollMetricsScheduled = false;

  const visibleItems = () => evidenceButtons.filter((button) => !button.closest(".evidence-item").hidden);

  function applyGallery() {
    const query = (searchInput?.value || "").trim().toLocaleLowerCase("es");
    let visibleCount = 0;

    galleryGroups.forEach((group) => {
      let groupCount = 0;
      const categoryMatches = activeFilter === "all" || group.dataset.galleryGroup === activeFilter;
      group.querySelectorAll(".evidence-item").forEach((figure) => {
        const trigger = figure.querySelector(".evidence-open");
        const searchable = [
          figure.textContent,
          trigger?.dataset.title,
          trigger?.dataset.caption,
          figure.querySelector("img")?.alt,
          trigger?.dataset.full
        ].join(" ").toLocaleLowerCase("es");
        const matches = categoryMatches && (!query || searchable.includes(query));
        figure.hidden = !matches;
        if (matches) {
          groupCount += 1;
          visibleCount += 1;
        }
      });
      group.hidden = groupCount === 0;
    });

    filterButtons.forEach((button) => {
      const selected = button.dataset.filter === activeFilter;
      button.classList.toggle("is-active", selected);
      button.setAttribute("aria-pressed", String(selected));
    });

    if (galleryCount) {
      const countLabel = visibleCount === 1 ? "evidencia visible" : "evidencias visibles";
      galleryCount.textContent = query
        ? visibleCount + " de 15 " + countLabel
        : visibleCount + " " + countLabel;
    }
    if (galleryEmpty) galleryEmpty.hidden = visibleCount !== 0;
    if (searchClear) searchClear.hidden = query.length === 0;
    scheduleScrollMetrics();
  }

  function updateViewer(button) {
    viewerImage.src = button.dataset.full;
    viewerImage.alt = button.querySelector("img").alt;
    viewerTitle.textContent = button.dataset.title;
    viewerCaption.textContent = button.dataset.caption;
    viewerOriginal.href = button.dataset.full;
    viewerCount.textContent = button.dataset.title.split(" · ")[0] + " · " + (currentIndex + 1) + " de " + visibleItems().length;
  }

  function showEvidence(button) {
    const items = visibleItems();
    const selected = items.indexOf(button);
    if (selected < 0) return;
    currentIndex = selected;
    lastTrigger = button;
    updateViewer(button);
    dialog.showModal();
    closeButton.focus();
  }

  function moveEvidence(direction) {
    const items = visibleItems();
    if (!items.length) return;
    currentIndex = (currentIndex + direction + items.length) % items.length;
    updateViewer(items[currentIndex]);
  }

  function setMenuOpen(open, restoreFocus = false) {
    if (!menuToggle || !mainNav) return;
    menuToggle.setAttribute("aria-expanded", String(open));
    menuToggle.setAttribute("aria-label", open ? "Cerrar menú" : "Abrir menú");
    menuToggle.querySelector(".menu-toggle-label").textContent = open ? "Cerrar" : "Menú";
    mainNav.classList.toggle("is-open", open);
    if (!open && restoreFocus) menuToggle.focus();
  }

  filterButtons.forEach((button) => {
    button.addEventListener("click", () => {
      activeFilter = button.dataset.filter;
      applyGallery();
    });
  });
  searchInput?.addEventListener("input", applyGallery);
  searchClear?.addEventListener("click", () => {
    searchInput.value = "";
    applyGallery();
    searchInput.focus();
  });
  resetGallery?.addEventListener("click", () => {
    activeFilter = "all";
    if (searchInput) searchInput.value = "";
    applyGallery();
    searchInput?.focus();
  });

  evidenceButtons.forEach((button) => button.addEventListener("click", () => showEvidence(button)));
  closeButton?.addEventListener("click", () => dialog.close());
  previousButton?.addEventListener("click", () => moveEvidence(-1));
  nextButton?.addEventListener("click", () => moveEvidence(1));
  dialog?.addEventListener("click", (event) => {
    if (event.target === dialog) dialog.close();
  });
  dialog?.addEventListener("close", () => {
    viewerImage.removeAttribute("src");
    if (lastTrigger && document.contains(lastTrigger)) lastTrigger.focus();
  });
  document.addEventListener("keydown", (event) => {
    if (dialog?.open) {
      if (event.key === "ArrowRight") {
        event.preventDefault();
        moveEvidence(1);
      } else if (event.key === "ArrowLeft") {
        event.preventDefault();
        moveEvidence(-1);
      }
      return;
    }
    if (event.key === "Escape" && menuToggle?.getAttribute("aria-expanded") === "true") {
      setMenuOpen(false, true);
    }
  });

  menuToggle?.addEventListener("click", () => {
    const open = menuToggle.getAttribute("aria-expanded") !== "true";
    setMenuOpen(open);
  });
  mainNav?.querySelectorAll("a").forEach((link) => {
    link.addEventListener("click", () => setMenuOpen(false));
  });
  document.addEventListener("click", (event) => {
    if (menuToggle?.getAttribute("aria-expanded") !== "true") return;
    if (!mainNav.contains(event.target) && !menuToggle.contains(event.target)) setMenuOpen(false);
  });
  window.addEventListener("resize", () => {
    if (window.innerWidth > 980) setMenuOpen(false);
  });

  const sectionLinks = Array.from(document.querySelectorAll('.main-nav a[href^="#"]'));
  const sections = sectionLinks
    .map((link) => document.querySelector(link.getAttribute("href")))
    .filter(Boolean);
  if ("IntersectionObserver" in window) {
    const sectionObserver = new IntersectionObserver((entries) => {
      const active = entries.filter((entry) => entry.isIntersecting)
        .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0];
      if (!active) return;
      sectionLinks.forEach((link) => {
        if (link.getAttribute("href") === "#" + active.target.id) {
          link.setAttribute("aria-current", "location");
        } else {
          link.removeAttribute("aria-current");
        }
      });
    }, { rootMargin: "-18% 0px -68% 0px", threshold: [0, .15, .35, .6] });
    sections.forEach((section) => sectionObserver.observe(section));
  }

  function updateScrollUI() {
    const scrollY = window.scrollY;
    const ratio = maxScroll > 0 ? Math.min(1, Math.max(0, scrollY / maxScroll)) : 0;
    const percent = Math.round(ratio * 100);
    readingProgressFill?.style.setProperty("transform", "scaleX(" + ratio + ")");
    readingProgress?.setAttribute("aria-valuenow", String(percent));
    const shouldHideBackToTop = scrollY < 500;
    if (backToTop && backToTop.hidden !== shouldHideBackToTop) backToTop.hidden = shouldHideBackToTop;
  }
  function scheduleScrollMetrics() {
    if (scrollMetricsScheduled) return;
    scrollMetricsScheduled = true;
    window.requestAnimationFrame(() => {
      maxScroll = Math.max(0, document.documentElement.scrollHeight - window.innerHeight);
      scrollMetricsScheduled = false;
      updateScrollUI();
    });
  }
  window.addEventListener("scroll", updateScrollUI, { passive: true });
  window.addEventListener("resize", scheduleScrollMetrics);
  window.addEventListener("load", scheduleScrollMetrics, { once: true });
  updateScrollUI();
  applyGallery();

  async function copyText(text) {
    if (navigator.clipboard && window.isSecureContext) {
      try {
        await navigator.clipboard.writeText(text);
        return true;
      } catch {
        // Fall through to the selection-based clipboard path.
      }
    }
    const temporary = document.createElement("textarea");
    temporary.value = text;
    temporary.setAttribute("readonly", "");
    temporary.style.position = "fixed";
    temporary.style.opacity = "0";
    document.body.append(temporary);
    temporary.select();
    temporary.setSelectionRange(0, temporary.value.length);
    let copied = false;
    try {
      copied = document.execCommand("copy");
    } finally {
      temporary.remove();
    }
    return copied;
  }

  document.querySelectorAll("[data-copy]").forEach((button) => {
    button.addEventListener("click", async () => {
      clearTimeout(copyStatusTimer);
      try {
        const copied = await copyText(button.dataset.copy);
        if (copyStatus) copyStatus.textContent = copied
          ? "Comando copiado al portapapeles."
          : "No se pudo copiar. Selecciona el comando en el bloque.";
      } catch {
        if (copyStatus) copyStatus.textContent = "No se pudo copiar. Selecciona el comando en el bloque.";
      }
      copyStatusTimer = window.setTimeout(() => {
        if (copyStatus) copyStatus.textContent = "";
      }, 5000);
    });
  });
})();
