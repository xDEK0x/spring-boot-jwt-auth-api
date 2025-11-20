// URL del endpoint de tu API (debe coincidir con tu backend)
const API_LOGIN_URL = 'api/v1/login';

// Variable para controlar el estado de envío y evitar múltiples clics
let isSubmitting = false;

// Función auxiliar para mostrar mensajes de error/alerta
function displayMessage(message, isError = false) {
    if (isError) {
        console.error("ALERTA DE ERROR:", message);
        alert(`Error: ${message}`);
    } else {
        console.log("MENSAJE:", message);
        alert(message);
    }
}

// Función asíncrona para iniciar sesión
async function iniciarSesion(event) {
    if (event) {
        event.preventDefault();
    }

    if (isSubmitting) {
        return;
    }

    const email = document.querySelector('#txtEmail').value.trim();
    const password = document.querySelector('#txtPassword').value;

    const errores = [];
    if (!email) errores.push('El email es obligatorio.');
    if (!password) errores.push('La contraseña es obligatoria.');

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (email && !emailRegex.test(email)) {
        errores.push('El formato del email no es válido.');
    }

    if (errores.length > 0) {
        displayMessage('Se encontraron los siguientes errores:\n' + errores.join('\n'), true);
        return;
    }

    const datos = {
        email: email,
        password: password
    };

    const submitBtn = document.getElementById('submitBtn');
    if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.textContent = 'Iniciando...';
        isSubmitting = true;
    }

    try {
        const request = await fetch(API_LOGIN_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(datos)
        });

        if (request.ok) {
            const responseJson = await request.json();
            const token = responseJson.token;

            if (token) {
                // ✅ CORRECCIÓN: Usar la clave 'token' para ser consistente con usuarios.js
                localStorage.setItem('token', token);
                // También guardamos los datos del usuario para mostrarlos en el panel
                localStorage.setItem('usuario', JSON.stringify(responseJson));

                displayMessage('Inicio de sesión exitoso. ¡Redirigiendo!');
                document.getElementById('loginForm').reset();

                setTimeout(() => {
                    window.location.href = 'index.html';
                }, 500);

            } else {
                displayMessage('Login exitoso, pero no se recibió el token de sesión.', true);
            }
        } else {
            let errorContent = 'Error al iniciar sesión. Inténtalo de nuevo.';
            try {
                const errorJson = await request.json();
                errorContent = errorJson.message || 'Usuario o contraseña incorrectos.';
            } catch (e) {
                errorContent = await request.text() || errorContent;
            }
            displayMessage(errorContent, true);
        }
    } catch (error) {
        console.error('Error en la solicitud de inicio de sesión:', error);
        displayMessage('Ocurrió un error de conexión con el servidor. Por favor, inténtalo de nuevo más tarde.', true);
    } finally {
        if (submitBtn) {
            submitBtn.disabled = false;
            submitBtn.textContent = 'Iniciar Sesión';
            isSubmitting = false;
        }
    }
}

document.addEventListener('DOMContentLoaded', function() {
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', iniciarSesion);
    }
});
