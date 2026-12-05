
document.addEventListener("DOMContentLoaded", function () {

    const layout = document.getElementById("appLayout");
    const toggle = document.getElementById("sidebarToggle");
    const overlay = document.getElementById("sidebarOverlay");

    if (!layout || !toggle) {
        console.error("LogiChain : sidebar ou bouton introuvable.");
        return;
    }

    const icon = toggle.querySelector("i");
    const mobileQuery = window.matchMedia("(max-width: 768px)");

    function updateButton() {
        const mobile = mobileQuery.matches;
        const isOpen = layout.classList.contains("sidebar-open");
        const isCollapsed = layout.classList.contains("sidebar-collapsed");

        if (icon) {
            if (mobile) {
                icon.className = isOpen ? "bi bi-x-lg" : "bi bi-list";
            } else {
                icon.className = isCollapsed
                    ? "bi bi-layout-sidebar-inset"
                    : "bi bi-layout-sidebar";
            }
        }

        toggle.setAttribute(
            "aria-expanded",
            String(mobile ? isOpen : !isCollapsed)
        );
    }

    function closeSidebar() {
        layout.classList.remove("sidebar-open");
        updateButton();
    }

    function restoreSidebar() {
        layout.classList.remove("sidebar-open");

        if (mobileQuery.matches) {
            layout.classList.remove("sidebar-collapsed");
        } else {
            const collapsed =
                localStorage.getItem("logichain-sidebar-collapsed") === "true";

            layout.classList.toggle("sidebar-collapsed", collapsed);
        }

        updateButton();
    }

    toggle.addEventListener("click", function () {

        if (mobileQuery.matches) {
            layout.classList.toggle("sidebar-open");
        } else {
            const collapsed =
                layout.classList.toggle("sidebar-collapsed");

            localStorage.setItem(
                "logichain-sidebar-collapsed",
                String(collapsed)
            );
        }

        updateButton();
    });

    if (overlay) {
        overlay.addEventListener("click", closeSidebar);
    }

    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape") {
            closeSidebar();
        }
    });

    document.querySelectorAll(".sidebar-link").forEach(function (link) {
        link.addEventListener("click", function () {
            if (mobileQuery.matches) {
                closeSidebar();
            }
        });
    });

    mobileQuery.addEventListener("change", restoreSidebar);

    restoreSidebar();
});
