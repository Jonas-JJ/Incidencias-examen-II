# Sistema de Gestion de Incidencias (API .NET + Android)

## 1. Arquitectura de la API
La API esta organizada en cuatro capas con dependencias hacia adentro:
- Dominio (IncidenciasApi.Domain): Entidades de negocio (Incidencia, UsuarioDemo) sin dependencias externas.
- Aplicacion (IncidenciasApi.Application): DTOs, contratos/interfaces (IIncidenciaRepository, IUsuarioRepository, IJwtTokenService, IIncidenciaService) y reglas de negocio/validacion (IncidenciaService).
- Infraestructura (IncidenciasApi.Infrastructure): Persistencia con Entity Framework Core y SQLite (AppDbContext, repositorios) y generacion de tokens JWT (JwtTokenService).
- Presentacion (IncidenciasApi.Presentation): Controladores HTTP (AuthController, IncidenciasController), autenticacion JWT y configuracion de middleware.

## 2. Diferencia entre JWT y OAuth 2.0
- JWT (JSON Web Token): Es un formato de token autocontenido (Header, Payload y Signature) codificado en Base64URL y firmado criptograficamente. Permite transportar claims (como sub, email, role y exp) y verificarse sin consultar una sesion en servidor, siempre que la firma y la expiracion sean validas. Un JWT por si solo es un formato de token, no un protocolo completo de autorizacion.
- OAuth 2.0: Es un marco/protocolo de autorizacion (con flujos como Authorization Code o Client Credentials) que define como un cliente obtiene permisos limitados para acceder a recursos en nombre de un usuario o aplicacion sin exponer credenciales. OAuth 2.0 puede emitir tokens opacos o tokens en formato JWT, por lo que ambos conceptos se complementan pero no son sinonimos.

## 3. Cuenta de prueba
Al iniciar la API por primera vez, si no existen usuarios en la base de datos, se crea automaticamente una cuenta de prueba configurable mediante configuracion o variables de entorno (sin subir secretos reales al repositorio):
- Email: demo@incidencias.local
- Password: Demo1234!

## 4. Como compilar y ejecutar

### API (ASP.NET Core)
dotnet build "api\IncidenciasApi\IncidenciasApi.slnx"
dotnet run --project "api\IncidenciasApi\IncidenciasApi.Presentation\IncidenciasApi.Presentation.csproj" --urls "http://0.0.0.0:5080"

### App Android (Android Studio)
1. Abre android\IncidenciasApp en Android Studio.
2. Sincroniza Gradle y ejecuta la app en un emulador o dispositivo fisico.

## 5. Configurar la URL de la API
- Emulador Android: usa http://10.0.2.2:5080/ para apuntar al localhost de tu PC.
- Dispositivo fisico: usa la IP LAN de tu PC en la misma red Wi-Fi (por ejemplo http://192.168.1.50:5080/) y manten habilitado el trafico HTTP de desarrollo (android:usesCleartextTraffic="true").

## 6. Verificacion del flujo completo
1. Peticion sin token (401): llama a GET /api/incidencias sin cabecera Authorization y comprueba que devuelve 401 Unauthorized.
2. Inicio de sesion: llama a POST /api/auth/login con la cuenta de prueba y obten el token JWT con expiracion (expiresAtUtc).
3. CRUD protegido con Bearer <token>:
   - POST /api/incidencias: valida titulo y descripcion obligatorios (400 si faltan; 201 si es valido).
   - GET /api/incidencias: devuelve el listado (200).
   - PUT /api/incidencias/{id}: actualiza la incidencia (204, o 404 si no existe).
   - PATCH /api/incidencias/{id}/estado: cambia el estado (204, o 404 si no existe).
   - DELETE /api/incidencias/{id}: elimina la incidencia (204, o 404 si no existe).
4. Flujo en Android: inicia sesion, verifica el listado, crea y edita una incidencia, cambia su estado, elimina con confirmacion y comprueba los mensajes de carga, validacion, error de conexion y sesion invalida o expirada.
