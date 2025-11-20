// --- Lógica del Lado del Cliente (Frontend) ---

// ✅ Inicialización cuando el DOM está listo
$(document).ready(function() { // Le dice al navegador que espere hasta que toda la estructura HTML esté cargada.
  cargarUsuarios().then(() => { // Llama a la función principal para obtener los datos.
    $('#usuarios').DataTable(); // Inicializa después de insertar los datos, Inicializa la tabla de DataTables
  });
});

/**
 * Función para obtener el Token JWT del localStorage.
 * Si no existe, redirige al login.
 * @returns {string | null} El token JWT o null si no existe.
 */
function getToken() {
    const token = localStorage.getItem('token');
    if (!token) {
        // Redirigir si no hay token (sesión no iniciada)
        alert('Sesión no iniciada. Por favor, inicia sesión.');
        window.location.href = 'login.html';
        return null;
    }
    return token;
}

/**
 * Helper para hacer peticiones autenticadas con JWT.
 * Centraliza el manejo de tokens y errores de autenticación.
 * @param {string} url - URL del endpoint
 * @param {Object} opciones - Opciones de fetch (method, body, etc.)
 * @returns {Promise<Response>} Respuesta del servidor
 */
async function fetchConToken(url, opciones = {}) {
    const token = getToken();
    if (!token) {
        throw new Error('No hay token disponible');
    }

    const headers = {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
        ...opciones.headers
    };

    const response = await fetch(url, {
        ...opciones,
        headers
    });

    // Manejo centralizado de errores de autenticación
    if (response.status === 401 || response.status === 403) {
        alert('Sesión expirada. Por favor, inicia sesión nuevamente.');
        localStorage.removeItem('token');
        localStorage.removeItem('usuario');
        window.location.href = 'login.html';
        throw new Error('Sesión expirada');
    }

    return response;
}

/**
* ✅ Función para cargar usuarios desde el servidor (PROTEGIDA POR JWT)
* ✅ Actualiza la tabla HTML con los datos obtenidos.
*/
async function cargarUsuarios() {
    try {
        const request = await fetchConToken('api/v1/usuarios', {
            method: 'GET'
        });

        if (request.ok) {
            const usuarios = await request.json();
            let listadoHtml = '';

            for (let usuario of usuarios) {
                const telefonoTexto = usuario.telefono === null ? '' : usuario.telefono;

                const usuarioHtml = `
                <tr>
                    <td>${usuario.id}</td>
                    <td>${usuario.nombre} ${usuario.apellido}</td>
                    <td>${usuario.email}</td>
                    <td>${telefonoTexto}</td>
                    <td>
                        <a href="#" onclick="eliminarUsuario(${usuario.id})"
                           class="btn btn-danger btn-circle btn-sm"
                           title="Eliminar usuario">
                            <i class="fas fa-trash"></i>
                        </a>
                    </td>
                </tr>
                `;
                listadoHtml += usuarioHtml;
            }

            document.querySelector('#usuarios tbody').innerHTML = listadoHtml;
        } else {
            alert('Error al cargar la lista de usuarios. Código: ' + request.status);
        }
    } catch (error) {
        console.error('Error al cargar usuarios:', error);
        // Si el error no es de autenticación (ya manejado por fetchConToken)
        if (error.message !== 'Sesión expirada') {
            alert('Ocurrió un error de conexión con el servidor.');
        }
    }
}

/**
 * ✅ Elimina un usuario por su ID (PROTEGIDA POR JWT).
 * ✅ Recarga la tabla sin refrescar toda la página.
 * ✅ @param {number} id - ID del usuario a eliminar
 */
async function eliminarUsuario(id) {
    if (!confirm('¿Estás seguro de que deseas eliminar este usuario?')) {
        return;
    }

    try {
        const request = await fetchConToken(`api/v1/usuarios/${id}`, {
            method: 'DELETE'
        });

        if (request.ok) {
            alert('Usuario eliminado exitosamente');

            // ✅ Recargar solo la tabla sin refrescar toda la página
            $('#usuarios').DataTable().destroy(); // Destruir DataTable actual
            await cargarUsuarios(); // Recargar datos
            $('#usuarios').DataTable(); // Reinicializar DataTable
        } else {
            alert('Error al eliminar el usuario. Código: ' + request.status);
        }
    } catch (error) {
        console.error('Error al eliminar usuario:', error);
        if (error.message !== 'Sesión expirada') {
            alert('Error de conexión al intentar eliminar el usuario.');
        }
    }
}

/**
 * ✅ Cierra la sesión del usuario.
 * ✅ Limpia el localStorage y redirige al login.
 */
function cerrarSesion() {
    if (confirm('¿Deseas cerrar sesión?')) {
        localStorage.removeItem('token');
        localStorage.removeItem('usuario');
        window.location.href = 'login.html';
    }
}

/**
 * ✅ Muestra la información del usuario logueado en la interfaz.
 * ✅ Útil para mostrar el nombre del usuario en el navbar.
 */
function mostrarUsuarioLogueado() {
    const usuarioStr = localStorage.getItem('usuario');
    if (usuarioStr) {
        try {
            const usuario = JSON.parse(usuarioStr);
            const nombreElemento = document.getElementById('nombreUsuario');
            if (nombreElemento) {
                nombreElemento.textContent = `${usuario.nombre} ${usuario.apellido}`;
            }
        } catch (e) {
            console.error('Error al parsear usuario:', e);
        }
    }
}

// Mostrar usuario al cargar la página
$(document).ready(function() {
    mostrarUsuarioLogueado();
});

// Mostrar usuario logueado
$(document).ready(function() {
    mostrarUsuarioLogueado();

    // Interceptar el clic en el botón de logout del modal
    $('#logoutModal .btn-primary').on('click', function(e) {
        e.preventDefault();
        cerrarSesion();
    });
});