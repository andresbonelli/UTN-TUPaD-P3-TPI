import type { ICategory, Product } from "../../../types";
import { actualizarContadorCarrito } from "../store";
import { getProducts, getCategories } from "../../../api";
import { getStoredCategory, storeCategory, clearStoredCategory, addToCart } from "../../../utils";

// Obtener todos los productos de la API (sin filtros)
let products: Product[] = [];
let mensajeError = "";

try {
  products = await getProducts();
} catch (error) {
  if (error instanceof Error) {
    mensajeError = error.message;
  }
}

// Filtrado de productos combinando la Categoría guardada en localStorage y la busqueda por nombre
const aplicarFiltrosYRenderizarProductos = async () => {
  const searchQuery = searchInput.value.toLowerCase();
  const categoryFilter = getStoredCategory();
  
  // 1. Filtrar por categoría si existe
  let productosFiltrados = categoryFilter 
  ? products.filter(p => p.categoria.id === categoryFilter.id)
  : products;
  
  // 2. Filtrar por nombre
  if (searchQuery) {
    productosFiltrados = productosFiltrados.filter(p =>
      p.nombre.toLowerCase().includes(searchQuery)
    );
  }

  // 3. Ordenar
  const sortSelect = document.getElementById("sort-select") as HTMLSelectElement;
  sortSelect?.addEventListener("change", aplicarFiltrosYRenderizarProductos);
  const sort = sortSelect.value;

  switch (sort) {
    case "az":
      productosFiltrados.sort((a, b) => a.nombre.localeCompare(b.nombre));
      break;
    case "za":
      productosFiltrados.sort((a, b) => b.nombre.localeCompare(a.nombre));
      break;
    case "precio-asc":
      productosFiltrados.sort((a, b) => a.precio - b.precio);
      break;
    case "precio-desc":
      productosFiltrados.sort((a, b) => b.precio - a.precio);
      break;
  }

  // 4. Actualizar titulo de la grilla de productos con el nombre de la Categoria seleccionada.
  const tituloProductos = document.getElementById("products-title") as HTMLHeadingElement;
  if (tituloProductos) {
    tituloProductos.textContent = categoryFilter?.nombre || "Todos los Productos";
  }

  renderizarProductos(productosFiltrados, mensajeError);
};

// Aplicar filtro y renderizar cada vez que se escriba algo en el input de búsqueda
const searchInput = document.getElementById("search-input") as HTMLInputElement;
searchInput.addEventListener("input", aplicarFiltrosYRenderizarProductos);

// Cargar categorias (por unica vez para evitar duplicados) y mostrar en el sidebar
const listaCategorias = document.getElementById("category-list") as HTMLUListElement;
const categorias: ICategory[] = await getCategories();

categorias.forEach((c) => {
  const li = document.createElement("li");
  li.classList.add("category-item");
  li.textContent = c.nombre;
  li.addEventListener("click", () => {
    storeCategory(c);
    // limpiar la búsqueda por nombre
    searchInput.value = ""; 
    aplicarFiltrosYRenderizarProductos();
  });
  listaCategorias.appendChild(li);
});

// Botón para "Ver todos"
document.getElementById("ver-todos")?.addEventListener("click", () => {
  clearStoredCategory();
  aplicarFiltrosYRenderizarProductos();
});

// Mostrar Productos
const renderizarProductos = (productos: Product[], mensajeError: string) => {
  const contenedorProductos = document.getElementById('contenedor-productos');
  const contadorProductos = document.getElementById('products-count');
  if (!contenedorProductos || !contadorProductos) return;

  // limpiar por las dudas el contenedor de productos para que no se dupliquen en cada renderizado
  contenedorProductos.innerHTML = "";
  contadorProductos.textContent = `${productos.length} productos`;

  if (productos.length === 0) {
    contenedorProductos.innerHTML = `
      <div class="empty-state">
        <h3 class="empty-state-title">No se encontraron productos</h3>
        <p class="empty-state-subtitle">${mensajeError || 'Intenta con otra búsqueda o filtro'}</p>
      </div>
    `;
    return;
  }

  productos.forEach(p => {
    const disponible = p.disponible && p.stock > 0;
    const article = document.createElement('article');
    article.classList.add('product-card');
    !disponible && article.classList.add('unavailable');
    article.innerHTML = `
      <div class="product-card-img-wrapper">
          <img src="${p.imagen}" alt="${p.nombre}" class="product-card-img" />
      </div>
      <div class="product-card-body">
          <span class="product-category-tag">${p.categoria.nombre}</span>
          <h3 class="product-name">${p.nombre}</h3>
          <p class="product-description">${p.descripcion ?? ""}</p>
          <div class="product-footer">
            <span class="product-price">$${p.precio}</span>
            <button 
              id="btn-add-${p.id}"
              class="btn-add-cart" 
              ${disponible ? '' : 'disabled'}
            >
              ${disponible ? 'Agregar' : 'Sin stock'}
            </button>
          </div>
      </div>
    `;
    // Navegar a pagina de detalle producto
    disponible && article.addEventListener("click", (e) => {
      // evitar que el click en "Agregar" también navegue
      if ((e.target as HTMLElement).closest(".btn-add-cart")) return;
      location.href = `/src/pages/store/productDetail/productDetail.html?id=${p.id}`;
    });
    
    contenedorProductos.appendChild(article);

    // Agregar funcionalidad al botón de agregar al carrito
    const btnAdd = document.getElementById(`btn-add-${p.id}`);
    
    btnAdd?.addEventListener('click', () => {
      addToCart(p, 1);
      actualizarContadorCarrito();

      const btn = btnAdd as HTMLButtonElement;
      const textoOriginal = btn.textContent;
      btn.textContent = "✓ Agregado";
      btn.classList.add("added");
      // evitar repetidos clicks sobre el mismo producto
      btn.disabled = true;
      setTimeout(() => {
        btn.textContent = textoOriginal;
        btn.classList.remove("added");
        btn.disabled = false;
      }, 1000);
    });
  });
};

// Carga inicial
aplicarFiltrosYRenderizarProductos();