import type { ICategory } from "../../../types";
import { createCategory, deleteCategory, getCategories, updateCategory } from "../../../api";

let categories: ICategory[] = [];
let mensajeError = "";

try {
  categories = await getCategories();
} catch (error) {
  if (error instanceof Error) {
    mensajeError = error.message;
  }
}

// renderizar categorias en la tabla con sus botones y acciones
const renderizarCategorias = (categorias: ICategory[], mensajeError: string) => {
  const container = document.getElementById("tbody-categorias") as HTMLTableSectionElement;
  container.innerHTML = ""; 

  if (mensajeError) {
    container.innerHTML = `<p class="msg-error">${mensajeError}</p>`;
    return;
  }

  if (categorias.length === 0) {
    container.innerHTML = "<p>No se encontraron categorías.</p>";
    return;
  }

  categorias.forEach((c) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
        <td>${c.id}</td>
        <td>${c.nombre}</td>
        <td class="admin-table-desc">${c.descripcion ?? "–"}</td>
        <td class="admin-table-actions">
            <button id="btn-edit-${c.id}" class="btn-admin-edit" type="button">Editar</button>
            <button id="btn-delete-${c.id}" class="btn-admin-delete" type="button">Eliminar</button>
        </td>
    `;
    container.appendChild(tr);

    // Botones y acciones de editar y eliminar
    const btnEditar = document.getElementById(`btn-edit-${c.id}`) as HTMLButtonElement;
    const btnEliminar = document.getElementById(`btn-delete-${c.id}`) as HTMLButtonElement;

    btnEditar.addEventListener("click", () => abrirModal(c));

    btnEliminar?.addEventListener("click", async () => {
          try {
            if (confirm(`¿Confirma que desea eliminar categoria "${c.nombre}"?`)) {
              await deleteCategory(c.id);
              categories = await getCategories();
              renderizarCategorias(categories, "");
            }
          } catch (error) {
            if (error instanceof Error) {
              alert(`Error al eliminar categoria: ${error.message}`);
            } else {
              alert("Ocurrió un error inesperado. Inténtalo de nuevo.");
            }
          }
        });
  });
};

// Elementos del modal
const form = document.querySelector<HTMLFormElement>("#create-category");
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

const modal = document.getElementById("modal-categoria") as HTMLDivElement;
const modalTitle = document.getElementById("modal-categoria-title") as HTMLHeadingElement;
const inputNombre = document.getElementById("nombre") as HTMLInputElement;
const inputDescripcion = document.getElementById("descripcion") as HTMLTextAreaElement;
const btnNueva = document.getElementById("btn-nueva-categoria") as HTMLButtonElement;
const btnClose = document.getElementById("btn-close-modal-categoria") as HTMLButtonElement;
const btnGuardar = document.querySelector("#modal-categoria .btn-submit") as HTMLButtonElement;

// variable de estado del modal para saber si editamos o guardamos
let editingCategory: ICategory | null = null;

const abrirModal = (categoria?: ICategory) => {
  editingCategory = categoria ?? null;
  modalTitle.textContent = categoria ? "Editar Categoría" : "Nueva Categoría";
  inputNombre.value = categoria?.nombre ?? "";
  inputDescripcion.value = categoria?.descripcion ?? "";
  if (mensaje) mensaje.innerHTML = "";
  modal.classList.remove("admin-hidden");
};

const cerrarModal = () => {
  modal.classList.add("admin-hidden");
};

// Boton general para crear nueva categoria
btnNueva.addEventListener("click", () => abrirModal());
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
  
  try {
    btnGuardar.disabled = true;
    btnGuardar.textContent = "Guardando...";
    if (editingCategory) {
      await updateCategory(editingCategory.id, nombre, descripcion);
    } else {
      await createCategory(nombre, descripcion);
    }
    cerrarModal();
    // refrescar la tabla
    categories = await getCategories();
    renderizarCategorias(categories, "");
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

renderizarCategorias(categories, mensajeError);