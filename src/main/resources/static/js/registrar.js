// ✅ Call the dataTables jQuery plugin
$(document).ready(function() {
    // ✅ Cargar los usuarios al cargar la página
});

// ✅ Variable para controlar el estado de envío y evitar múltiples clics
let isSubmitting = false;

// ✅ Función asíncrona para registrar un usuario
async function registrarUsuario(event) {

    // Prevenir el envío tradicional del formulario si se llama desde el evento submit
    if (event) {
        event.preventDefault();
    }

    if (isSubmitting) {
        return; // Si ya se está enviando, no hacer nada
    }

    // Obtener los valores de los campos del formulario, aplicando .trim() para limpiar espacios
    const nombre = document.querySelector('#nombre').value.trim();
    const apellido = document.querySelector('#apellido').value.trim();
    const email = document.querySelector('#email').value.trim();
    const telefonoInput = document.querySelector('#telefono').value.trim(); // No es obligatorio, puede estar vacío
    const password = document.querySelector('#password').value; // No hacer trim() a la contraseña
    const repetirPassword = document.querySelector('#repetirPassword').value;

    // --- Validaciones Mejoradas ---
    const errores = [];
    if (!nombre) errores.push('El nombre es obligatorio.');
    if (!apellido) errores.push('El apellido es obligatorio.');
    if (!email) errores.push('El email es obligatorio.');
    if (!password) errores.push('La contraseña es obligatoria.');

    // Validar formato de email con una expresión regular
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (email && !emailRegex.test(email)) {
        errores.push('El formato del email no es válido.');
    }

    // Validar si las contraseñas coinciden
    // CORREGIDO: Usar la variable 'repetirPassword' correctamente
    if (password !== repetirPassword) {
        errores.push('Las contraseñas no coinciden. Por favor, inténtalo de nuevo.');
    }

    // Si hay errores, mostrarlos todos y detener la ejecución
    if (errores.length > 0) {
        alert('Se encontraron los siguientes errores:\n' + errores.join('\n'));
        return;
    }
    // --- Fin de Validaciones Mejoradas ---

    // Crear un objeto con los datos del usuario, para enviar al servidor
    const usuario = {
        nombre: nombre,
        apellido: apellido,
        email: email,
        // CORREGIDO: Usar telefonoInput para la lógica || null
        telefono: telefonoInput || null, // Si está vacío, enviar null
        password: password // Solo enviamos la contraseña principal
    };

    // --- Retroalimentación del Botón de Envío ---
    const submitBtn = document.getElementById('submitBtn'); // Usaremos un ID para el botón
    if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.textContent = 'Enviando...';
        isSubmitting = true; // Indicar que se está enviando
    }
    // --- Fin Retroalimentación del Botón de Envío ---

    try {
        // Realizar la solicitud POST a la API
        const request = await fetch('api/v1/registro', {
            method: 'POST',
            headers: {
                'Accept': 'application/json',
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(usuario)
        });

        // Verificar si la solicitud fue exitosa (código de estado 2xx)
        if (request.ok) {
            // CORREGIDO: Eliminar el segundo argumento 'true' de alert()
            alert('Usuario registrado exitosamente');
            // Limpiar el formulario y redirigir
            const form = document.getElementById('registroForm'); // Asumimos un ID para el formulario
            if (form) {
                form.reset(); // Limpiar todos los campos del formulario
            }
            // Recargar la página después de un pequeño retraso para que el usuario vea el mensaje
            setTimeout(() => {
                window.location.href = 'login.html'; // Redirigir a login.html
            }, 500); // Un retraso menor, ya que alert bloquea la ejecución
        } else {
            // Si la solicitud no fue exitosa, obtener el mensaje de error del servidor si está disponible
            let errorContent = 'Error desconocido al registrar el usuario.';
            try {
                const errorJson = await request.json();
                errorContent = errorJson.message || JSON.stringify(errorJson, null, 2);
            } catch (e) {
                errorContent = await request.text(); // Fallback si no es JSON
            }
            alert(`Error al registrar el usuario: ${errorContent}`);
        }
    } catch (error) {
        // Capturar errores de red o cualquier otra excepción durante la solicitud
        console.error('Error en la solicitud de registro:', error);
        alert('Ocurrió un error de conexión. Por favor, inténtalo de nuevo más tarde.');
    } finally {
        // --- Restaurar Botón de Envío ---
        if (submitBtn) {
            submitBtn.disabled = false;
            submitBtn.textContent = 'Registrarse';
            isSubmitting = false; // Restablecer el estado
        }
        // --- Fin Restaurar Botón de Envío ---
    }
}

// --- Event Listener para el Formulario ---
// Se ejecuta una vez que todo el DOM ha sido cargado
document.addEventListener('DOMContentLoaded', function() {
    const registroForm = document.getElementById('registroForm'); // Asumimos un ID para el formulario
    if (registroForm) {
        registroForm.addEventListener('submit', registrarUsuario); // Llamar a registrarUsuario en el envío del formulario
    }
});
// --- Fin Event Listener ---

