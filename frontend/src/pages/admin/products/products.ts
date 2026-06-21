import type { CreateProductDTO, ICategory, Product } from "../../../types";
import { createProduct, deleteProduct, getCategories, getProducts, updateProduct } from "../../../api";

// Obtener todos los productos de la API (sin filtros)
let products: Product[] = [];
let categories: ICategory[] = [];
let mensajeError = "";

try {
  products = await getProducts();
  categories = await getCategories();
} catch (error) {
  if (error instanceof Error) {
    mensajeError = error.message;
  }
}

// Renderizar productos en el DOM
const renderizarProductos = (productos: Product[], mensajeError: string) => {
  const container = document.getElementById("tbody-productos") as HTMLTableSectionElement;
  container.innerHTML = ""; 

  if (mensajeError) {
    container.innerHTML = `<p class="msg-error">${mensajeError}</p>`;
    return;
  }

  if (productos.length === 0) {
    container.innerHTML = "<p>No se encontraron productos.</p>";
    return;
  }

  productos.forEach((p) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
        <td>${p.id}</td>
        <td>
            <img
                src="${p.imagen}"
                alt="${p.nombre}"
                class="admin-table-img"
                />
            </td>
        <td>${p.nombre}</td>
        <td class="admin-table-desc">${p.descripcion ?? "–"}</td>
        <td>$${p.precio.toFixed(2)}</td>
        <td>${p.categoria.nombre}</td>
        <td>${p.stock}</td>
        <td>
            <span class="product-badge ${p.disponible ? "available" : "unavailable"}">
                ${p.disponible ? "Disponible" : "No disponible"}
            </span>
        </td>
        <td class="admin-table-actions">
            <button id="btn-edit-${p.id}" class="btn-admin-edit" type="button">Editar</button>
            <button id="btn-delete-${p.id}" class="btn-admin-delete" type="button">Eliminar</button>
        </td>

    `;
    container.appendChild(tr);

    // Botones
    const btnEditar = document.getElementById(`btn-edit-${p.id}`) as HTMLButtonElement;
    const btnEliminar = document.getElementById(`btn-delete-${p.id}`) as HTMLButtonElement;

    btnEditar.addEventListener("click", () => abrirModal(p));

    btnEliminar?.addEventListener("click", async () => {
      try {
        if (confirm(`¿Confirma que desea eliminar el producto "${p.nombre}"?`)) {
          await deleteProduct(p.id);
          products = await getProducts();
          renderizarProductos(products, "");
        }
      } catch (error) {
        if (error instanceof Error) {
          alert(`Error al eliminar el producto: ${error.message}`);
        } else {
          alert("Ocurrió un error inesperado. Inténtalo de nuevo.");
        }
      }
    });
  });
};

// Modal elements
const form = document.querySelector<HTMLFormElement>("#create-product");
const mensaje = document.querySelector<HTMLDivElement>("#mensaje");
const inputs = form?.querySelectorAll("input");

// Limpiar el mensaje de error si el usuario escribe de nuevo
inputs?.forEach(input => {
    input.addEventListener("input", () => {
      if (mensaje) {
        mensaje.innerHTML = "";
      }
    });
  });

const modal = document.getElementById("modal-producto") as HTMLDivElement;
const modalTitle = document.getElementById("modal-producto-title") as HTMLHeadingElement;
const inputNombre = document.getElementById("nombre") as HTMLInputElement;
const inputDescripcion = document.getElementById("descripcion") as HTMLTextAreaElement;
const inputPrecio = document.getElementById("precio") as HTMLInputElement;
const inputStock = document.getElementById("stock") as HTMLInputElement;
const inputCategoria = document.getElementById("categoria") as HTMLSelectElement;
const inputImagen = document.getElementById("imagen") as HTMLInputElement;
const inputDisponible = document.getElementById("disponible") as HTMLInputElement;
const btnNuevo = document.getElementById("btn-nuevo-producto") as HTMLButtonElement;
const btnClose = document.getElementById("btn-close-modal-producto") as HTMLButtonElement;
const btnGuardar = document.querySelector("#modal-producto .btn-submit") as HTMLButtonElement;

let editingProduct: Product | null = null;

const abrirModal = (producto?: Product) => {
  editingProduct = producto || null;
  modalTitle.textContent = producto ? "Editar Producto" : "Nuevo Producto";
  inputNombre.value = producto?.nombre ?? "";
  inputDescripcion.value = producto?.descripcion ?? "";
  inputPrecio.value = producto?.precio.toString() ?? "0.00";
  inputStock.value = producto?.stock.toString() ?? "0";
  inputCategoria.innerHTML = categories.map(c => `<option value="${c.id}">${c.nombre}</option>`).join("");
  inputCategoria.value = producto?.categoria.id.toString() ?? categories[0]?.id.toString() ?? "";
  inputImagen.value = producto?.imagen ?? "";
  inputDisponible.checked = producto ? producto.disponible : true;
  modal.classList.remove("admin-hidden");
};

const cerrarModal = () => {
  modal.classList.add("admin-hidden");
};

btnNuevo.addEventListener("click", () => abrirModal());
btnClose.addEventListener("click", cerrarModal);

// Cerrar al clickear el overlay fuera del modal
modal.addEventListener("click", (e) => {
  if (e.target === modal) cerrarModal();
});

form?.addEventListener("submit", async (e: SubmitEvent) => {
  e.preventDefault();
  const formElement = e.currentTarget as HTMLFormElement;
  const formData = new FormData(formElement);

  const nombre = formData.get("nombre") as string;
  const descripcion = formData.get("descripcion") as string;
  const precio = parseFloat(formData.get("precio") as string);
  const stock = parseInt(formData.get("stock") as string, 10);
  const categoriaId = parseInt(formData.get("categoria") as string, 10);
  const imagen = formData.get("imagen") as string;
  const disponible = (formData.get("disponible") as string) === "on";

  console.log("Inputs: ",{ nombre, descripcion, precio, stock, categoriaId, imagen, disponible });

  try {
    btnGuardar.disabled = true;
    btnGuardar.textContent = "Guardando...";
    const data: CreateProductDTO = {
      nombre,
      descripcion,
      precio,
      stock,
      categoriaId,
      imagen,
      disponible
    }
    if (editingProduct) {
      await updateProduct(editingProduct.id, data);
    } else {
      await createProduct(data);
    }
    cerrarModal();
    products = await getProducts();
    renderizarProductos(products, "");
  } catch (error) {
    if (error instanceof Error) {
      if (mensaje) {
        mensaje.innerHTML = `<p class="msg-error">${error.message}</p>`;
      }
    } else {
      if (mensaje) {
        mensaje.innerHTML = `<p class="msg-error">Ocurrió un error inesperado. Inténtalo de nuevo.</p>`;
      }
    }
  } finally {
    btnGuardar.disabled = false;
    btnGuardar.textContent = "Guardar";
  }

});

renderizarProductos(products, mensajeError);