"use strict";

const I18N = {
    es: {
        title: "Cliente REST - Aroma & Código",
        subtitle: "Consumidor independiente HTML5 + JavaScript Fetch para la API JAX-RS",
        apiUrlLabel: "URL Base API:",
        btnConnect: "Conectar / Recargar",
        readyMsg: "Listo para consumir la API REST. Haz clic en \"Conectar / Recargar\" para listar productos.",
        formCreateTitle: "Registrar Nuevo Producto (POST /api/productos)",
        formEditTitle: "Actualizar Producto (PUT /api/productos/",
        lblCode: "Código",
        lblName: "Nombre",
        lblCategory: "Categoría",
        lblPrice: "Precio (MXN)",
        lblStock: "Stock",
        lblDesc: "Descripción",
        lblStatus: "Estado",
        lblActions: "Acciones",
        btnSave: "Guardar vía API",
        btnReset: "Limpiar",
        detailTitle: "Detalle del Producto y Consola HTTP/JSON",
        detailHint: "Selecciona \"Ver detalle\" en cualquier producto para ejecutar GET /api/productos/{id}.",
        lastResponse: "Última respuesta REST",
        catalogTitle: "Catálogo de Productos (GET /api/productos)",
        allCategories: "Todas las categorías",
        btnFilter: "Filtrar",
        quickOrderTitle: "Crear Pedido Rápido (POST /api/pedidos)",
        lblEmpId: "ID Empleado",
        lblProdId: "ID Producto",
        lblQty: "Cantidad",
        lblPromo: "Promoción",
        btnCreateOrder: "Enviar Pedido POST",
        available: "DISPONIBLE",
        unavailable: "NO DISPONIBLE",
        btnDetail: "Ver detalle",
        btnEdit: "Editar",
        btnDelete: "Eliminar"
    },
    en: {
        title: "REST Client - Aroma & Código",
        subtitle: "Standalone HTML5 + JavaScript Fetch consumer for the JAX-RS API",
        apiUrlLabel: "API Base URL:",
        btnConnect: "Connect / Reload",
        readyMsg: "Ready to consume the REST API. Click \"Connect / Reload\" to load products.",
        formCreateTitle: "Create New Product (POST /api/productos)",
        formEditTitle: "Update Product (PUT /api/productos/",
        lblCode: "Code",
        lblName: "Name",
        lblCategory: "Category",
        lblPrice: "Price (MXN)",
        lblStock: "Stock",
        lblDesc: "Description",
        lblStatus: "Status",
        lblActions: "Actions",
        btnSave: "Save via API",
        btnReset: "Reset",
        detailTitle: "Product Detail & HTTP/JSON Console",
        detailHint: "Click \"Details\" on any product row to execute GET /api/productos/{id}.",
        lastResponse: "Latest REST Response",
        catalogTitle: "Product Catalog (GET /api/productos)",
        allCategories: "All categories",
        btnFilter: "Filter",
        quickOrderTitle: "Quick Order (POST /api/pedidos)",
        lblEmpId: "Employee ID",
        lblProdId: "Product ID",
        lblQty: "Quantity",
        lblPromo: "Promotion",
        btnCreateOrder: "Send POST Order",
        available: "AVAILABLE",
        unavailable: "UNAVAILABLE",
        btnDetail: "Details",
        btnEdit: "Edit",
        btnDelete: "Delete"
    }
};

let currentLang = "es";

const els = {
    apiBaseUrl: document.getElementById("apiBaseUrl"),
    langSelect: document.getElementById("langSelect"),
    btnRefreshAll: document.getElementById("btnRefreshAll"),
    statusBanner: document.getElementById("statusBanner"),
    formTitle: document.getElementById("formTitle"),
    productForm: document.getElementById("productForm"),
    prodId: document.getElementById("prodId"),
    prodCodigo: document.getElementById("prodCodigo"),
    prodNombre: document.getElementById("prodNombre"),
    prodCategoria: document.getElementById("prodCategoria"),
    prodPrecio: document.getElementById("prodPrecio"),
    prodStock: document.getElementById("prodStock"),
    prodDescripcion: document.getElementById("prodDescripcion"),
    btnResetForm: document.getElementById("btnResetForm"),
    productDetailBox: document.getElementById("productDetailBox"),
    jsonInspector: document.getElementById("jsonInspector"),
    filterCategory: document.getElementById("filterCategory"),
    btnFilter: document.getElementById("btnFilter"),
    productsTableBody: document.getElementById("productsTableBody"),
    quickOrderForm: document.getElementById("quickOrderForm"),
    orderEmpleadoId: document.getElementById("orderEmpleadoId"),
    orderProductoId: document.getElementById("orderProductoId"),
    orderCantidad: document.getElementById("orderCantidad"),
    orderPromo: document.getElementById("orderPromo")
};

function apiUrl(path) {
    return els.apiBaseUrl.value.replace(/\/+$/, "") + path;
}

function setBanner(type, text) {
    els.statusBanner.className = "status-banner " + type;
    els.statusBanner.textContent = text;
}

function showInspector(method, url, status, payload) {
    els.jsonInspector.textContent = JSON.stringify(
        { method, url, httpStatus: status, body: payload },
        null,
        2
    );
}

function applyLanguage(lang) {
    currentLang = I18N[lang] ? lang : "es";
    const dict = I18N[currentLang];
    document.documentElement.lang = currentLang;
    document.querySelectorAll("[data-i18n]").forEach((node) => {
        const key = node.getAttribute("data-i18n");
        if (dict[key]) {
            node.textContent = dict[key];
        }
    });
}

async function apiRequest(method, path, body = null) {
    const url = apiUrl(path);
    const options = {
        method,
        headers: { "Accept": "application/json" }
    };
    if (body !== null) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }

    const response = await fetch(url, options);
    const text = await response.text();
    let parsed = null;
    if (text) {
        try {
            parsed = JSON.parse(text);
        } catch {
            parsed = text;
        }
    }

    showInspector(method, url, response.status, parsed);
    if (!response.ok) {
        const msg = (parsed && parsed.message) ? parsed.message : `HTTP ${response.status}`;
        throw new Error(msg);
    }
    return parsed;
}

async function loadProducts() {
    const cat = els.filterCategory.value;
    const query = cat ? `?categoria=${encodeURIComponent(cat)}` : "";
    try {
        const products = await apiRequest("GET", `/productos${query}`);
        renderProducts(products);
        setBanner("success", `GET /productos OK (${products.length} registros)`);
    } catch (err) {
        setBanner("error", `Error al consultar productos: ${err.message}`);
    }
}

function renderProducts(products) {
    const dict = I18N[currentLang];
    if (!Array.isArray(products) || products.length === 0) {
        els.productsTableBody.innerHTML = `<tr><td colspan="8" class="empty">No hay productos registrados.</td></tr>`;
        return;
    }

    els.productsTableBody.innerHTML = products.map((p) => `
        <tr>
            <td>${p.id}</td>
            <td><strong>${escapeHtml(p.codigo)}</strong></td>
            <td>${escapeHtml(p.nombre)}</td>
            <td>${escapeHtml(p.categoria)}</td>
            <td>$${Number(p.precio).toFixed(2)}</td>
            <td>${p.stock}</td>
            <td>
                <span class="badge ${p.disponible && p.stock > 0 ? "badge-ok" : "badge-off"}">
                    ${p.disponible && p.stock > 0 ? dict.available : dict.unavailable}
                </span>
            </td>
            <td class="actions-cell">
                <button class="btn btn-sm btn-secondary" onclick="viewProductDetail(${p.id})">${dict.btnDetail}</button>
                <button class="btn btn-sm btn-primary" onclick="loadProductToForm(${p.id})">${dict.btnEdit}</button>
                <button class="btn btn-sm btn-danger" onclick="deleteProduct(${p.id})">${dict.btnDelete}</button>
            </td>
        </tr>
    `).join("");
}

window.viewProductDetail = async function (id) {
    try {
        const p = await apiRequest("GET", `/productos/${id}`);
        els.productDetailBox.innerHTML = `
            <strong>${escapeHtml(p.codigo)} - ${escapeHtml(p.nombre)}</strong><br>
            <span>Categoría: ${escapeHtml(p.categoria)}</span> |
            <span>Precio: <strong>$${Number(p.precio).toFixed(2)} MXN</strong></span> |
            <span>Stock: <strong>${p.stock}</strong></span><br>
            <p style="margin-top:6px;">${escapeHtml(p.descripcion || "Sin descripción.")}</p>
        `;
        setBanner("success", `GET /productos/${id} OK`);
    } catch (err) {
        setBanner("error", `Error al consultar detalle: ${err.message}`);
    }
};

window.loadProductToForm = async function (id) {
    try {
        const p = await apiRequest("GET", `/productos/${id}`);
        els.prodId.value = p.id;
        els.prodCodigo.value = p.codigo;
        els.prodNombre.value = p.nombre;
        els.prodCategoria.value = p.categoria;
        els.prodPrecio.value = p.precio;
        els.prodStock.value = p.stock;
        els.prodDescripcion.value = p.descripcion || "";
        els.formTitle.textContent = `${I18N[currentLang].formEditTitle}${p.id})`;
        setBanner("info", `Editando producto #${p.id}. Modifica los campos y guarda vía PUT.`);
    } catch (err) {
        setBanner("error", err.message);
    }
};

window.deleteProduct = async function (id) {
    if (!confirm(`¿Eliminar producto ID ${id} vía DELETE /api/productos/${id}?`)) {
        return;
    }
    try {
        await apiRequest("DELETE", `/productos/${id}`);
        setBanner("success", `DELETE /productos/${id} ejecutado correctamente (204 No Content).`);
        await loadProducts();
    } catch (err) {
        setBanner("error", `No se pudo eliminar: ${err.message}`);
    }
};

function resetProductForm() {
    els.productForm.reset();
    els.prodId.value = "";
    els.prodStock.value = "15";
    els.formTitle.textContent = I18N[currentLang].formCreateTitle;
}

els.productForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const codigo = els.prodCodigo.value.trim();
    const nombre = els.prodNombre.value.trim();
    const precio = Number(els.prodPrecio.value);
    const stock = Number(els.prodStock.value);

    if (!codigo || !nombre || Number.isNaN(precio) || precio <= 0 || Number.isNaN(stock) || stock < 0) {
        setBanner("error", "Valida los campos: código y nombre obligatorios, precio > 0 y stock >= 0.");
        return;
    }

    const payload = {
        codigo,
        nombre,
        descripcion: els.prodDescripcion.value.trim(),
        categoria: els.prodCategoria.value,
        precio,
        stock,
        disponible: stock > 0
    };

    const id = els.prodId.value;
    try {
        if (id) {
            await apiRequest("PUT", `/productos/${id}`, payload);
            setBanner("success", `PUT /productos/${id} actualizado correctamente.`);
        } else {
            await apiRequest("POST", "/productos", payload);
            setBanner("success", "POST /productos creado correctamente (201 Created).");
        }
        resetProductForm();
        await loadProducts();
    } catch (err) {
        setBanner("error", `Error al guardar producto: ${err.message}`);
    }
});

els.quickOrderForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
        empleadoId: Number(els.orderEmpleadoId.value),
        clienteId: null,
        codigoPromocion: els.orderPromo.value,
        items: [
            {
                productoId: Number(els.orderProductoId.value),
                cantidad: Number(els.orderCantidad.value),
                notas: "Registrado desde Cliente REST"
            }
        ]
    };

    try {
        const pedido = await apiRequest("POST", "/pedidos", payload);
        setBanner("success", `Pedido ${pedido.folio} creado vía POST /pedidos por $${pedido.total} MXN (stock descontado).`);
        await loadProducts();
    } catch (err) {
        setBanner("error", `Error al crear pedido: ${err.message}`);
    }
});

function escapeHtml(text) {
    return String(text ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;");
}

els.btnRefreshAll.addEventListener("click", loadProducts);
els.btnFilter.addEventListener("click", loadProducts);
els.btnResetForm.addEventListener("click", resetProductForm);
els.langSelect.addEventListener("change", (e) => {
    applyLanguage(e.target.value);
    loadProducts();
});

applyLanguage("es");
loadProducts();
