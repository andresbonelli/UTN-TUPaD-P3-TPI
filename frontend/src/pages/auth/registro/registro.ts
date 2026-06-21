import type { RegisterUser } from "../../../types";
import { registrar } from "../../../api/auth";

const form = document.querySelector<HTMLFormElement>("#registro");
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

form?.addEventListener("submit", async (e: SubmitEvent) => {
  e.preventDefault();

  const formElement = e.currentTarget as HTMLFormElement;

  const formData = new FormData(formElement);

  const nuevoUsuario: RegisterUser = {
    nombre: formData.get("nombre") as string,
    apellido: formData.get("apellido") as string,
    mail: formData.get("email") as string,
    celular: formData.get("celular") as string,
    clave: formData.get("password") as string,
    confirmarClave: formData.get("confirm-password") as string,
  };

  try {
    await registrar(nuevoUsuario);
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
  }
});