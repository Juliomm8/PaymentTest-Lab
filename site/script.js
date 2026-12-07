(() => {
  "use strict";

  const filterButtons = Array.from(document.querySelectorAll("[data-filter]"));
  const galleryGroups = Array.from(document.querySelectorAll("[data-gallery-group]"));
  const evidenceButtons = Array.from(document.querySelectorAll(".evidence-open"));
  const dialog = document.querySelector("#image-viewer");
  const viewerImage = document.querySelector("#viewer-image");
  const viewerTitle = document.querySelector("#viewer-title");
  const viewerCaption = document.querySelector("#viewer-caption");
  const viewerCount = document.querySelector("#viewer-count");
  const viewerOriginal = document.querySelector("#viewer-original");
  const closeButton = document.querySelector(".viewer-close");
  const previousButton = document.querySelector("[data-viewer-prev]");
  const nextButton = document.querySelector("[data-viewer-next]");
  let currentIndex = 0;
  let lastTrigger = null;

  const visibleItems = () => evidenceButtons.filter((button) => {
    const group = button.closest("[data-exercise]");
    return group && !group.closest("[data-gallery-group]").hidden;
  });

  function setFilter(category) {
    galleryGroups.forEach((group) => {
      group.hidden = category !== "all" && group.dataset.galleryGroup !== category;
    });
    filterButtons.forEach((button) => {
      const active = button.dataset.filter === category;
      button.classList.toggle("is-active", active);
      button.setAttribute("aria-pressed", String(active));
    });
  }

  function showEvidence(button) {
    const items = visibleItems();
    const selected = items.indexOf(button);
    currentIndex = selected >= 0 ? selected : 0;
    const item = items[currentIndex];
    if (!item) return;
    lastTrigger = item;
    viewerImage.src = item.dataset.full;
    viewerImage.alt = item.querySelector("img").alt;
    viewerTitle.textContent = item.dataset.title;
    viewerCaption.textContent = item.dataset.caption;
    viewerOriginal.href = item.dataset.full;
    viewerCount.textContent = (currentIndex + 1) + " de " + items.length;
    dialog.showModal();
    closeButton.focus();
  }

  function moveEvidence(direction) {
    const items = visibleItems();
    if (!items.length) return;
    currentIndex = (currentIndex + direction + items.length) % items.length;
    const item = items[currentIndex];
    viewerImage.src = item.dataset.full;
    viewerImage.alt = item.querySelector("img").alt;
    viewerTitle.textContent = item.dataset.title;
    viewerCaption.textContent = item.dataset.caption;
    viewerOriginal.href = item.dataset.full;
    viewerCount.textContent = (currentIndex + 1) + " de " + items.length;
  }

  filterButtons.forEach((button) => {
    button.addEventListener("click", () => setFilter(button.dataset.filter));
  });
  evidenceButtons.forEach((button) => {
    button.addEventListener("click", () => showEvidence(button));
  });
  closeButton.addEventListener("click", () => dialog.close());
  previousButton.addEventListener("click", () => moveEvidence(-1));
  nextButton.addEventListener("click", () => moveEvidence(1));
  dialog.addEventListener("click", (event) => {
    if (event.target === dialog) dialog.close();
  });
  dialog.addEventListener("close", () => {
    viewerImage.removeAttribute("src");
    if (lastTrigger && document.contains(lastTrigger)) lastTrigger.focus();
  });
  document.addEventListener("keydown", (event) => {
    if (!dialog.open) return;
    if (event.key === "ArrowRight") {
      event.preventDefault();
      moveEvidence(1);
    } else if (event.key === "ArrowLeft") {
      event.preventDefault();
      moveEvidence(-1);
    }
  });

  document.querySelectorAll("[data-copy]").forEach((button) => {
    button.addEventListener("click", async () => {
      const originalLabel = button.textContent;
      try {
        await navigator.clipboard.writeText(button.dataset.copy);
        button.textContent = "Copiado";
      } catch {
        button.textContent = "Selecciona el comando";
      }
      window.setTimeout(() => { button.textContent = originalLabel; }, 1800);
    });
  });
})();
