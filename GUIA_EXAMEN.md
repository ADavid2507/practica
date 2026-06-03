# Guía de Examen — Spring MVC + Thymeleaf + Bootstrap Modals

---

## 1. ESTRUCTURA GENERAL DEL PROYECTO

```
Controller  →  recibe petición HTTP
    ↓
Service     →  lógica de negocio
    ↓
Repository  →  acceso a BD (JPA)
    ↓
Model       →  entidad (@Entity)
    ↓
HTML (Thymeleaf) → vista que renderiza el servidor
```

---

## 2. CONTROLLER — Lo que debes recordar

### Anotaciones clave

| Anotación | Para qué sirve |
|---|---|
| `@Controller` | Marca la clase como controlador MVC (devuelve vistas) |
| `@RequestMapping("/ruta")` | Prefijo base de todas las rutas de la clase |
| `@GetMapping` | Maneja peticiones GET (mostrar página) |
| `@PostMapping("/guardar")` | Maneja peticiones POST (formularios) |
| `@PathVariable Long id` | Captura `{id}` de la URL |
| `@ModelAttribute("nombre")` | Recibe el objeto del formulario |
| `@RequestParam("campo")` | Recibe un campo suelto del formulario |

### Patrón GET — mostrar la página

```java
@GetMapping
public String index(Model model) {
    model.addAttribute("pedidos", pedidoService.findAll());   // lista para la tabla
    model.addAttribute("clientes", clienteService.findAll()); // lista para el <select>
    model.addAttribute("pedido", new Pedido());               // objeto vacío para el form crear
    return "pedido/index";  // → templates/pedido/index.html
}
```

**Regla**: todo lo que necesita la vista va en `model.addAttribute("clave", valor)`.

### Patrón POST — guardar

```java
@PostMapping("/guardar")
public String guardar(@ModelAttribute("pedido") Pedido pedido,
                      @RequestParam("clienteId") Long clienteId) {
    // 1. buscar entidad relacionada por id
    Cliente cliente = clienteService.read(clienteId)
        .orElseThrow(() -> new RuntimeException("No encontrado"));
    // 2. setear la relación en el objeto
    pedido.setCliente(cliente);
    // 3. guardar
    pedidoService.save(pedido);
    // 4. redirigir para evitar reenvío del formulario (PRG pattern)
    return "redirect:/pedido";
}
```

### Patrón POST — actualizar (con id en URL)

```java
@PostMapping("/actualizar/{id}")
public String editar(@PathVariable Long id,
                     @ModelAttribute("pedido") Pedido pedido,
                     @RequestParam("clienteId") Long clienteId) {
    Cliente c = clienteService.read(clienteId)
        .orElseThrow(() -> new RuntimeException("No encontrado"));
    pedido.setId_pedido(id);   // ← asignar el id manualmente (no viene en el form)
    pedido.setCliente(c);
    pedidoService.update(pedido);
    return "redirect:/pedido";
}
```

### Patrón POST — eliminar

```java
@PostMapping("/eliminar/{id}")
public String eliminar(@PathVariable Long id) {
    pedidoService.delete(id);
    return "redirect:/pedido";
}
```

### Regla de oro del redirect

> Siempre `return "redirect:/ruta"` después de POST para que al refrescar no se reenvíe el formulario.

---

## 3. THYMELEAF — Sintaxis esencial

### Setup obligatorio en `<html>`

```html
<html lang="es" xmlns:th="http://www.thymeleaf.org">
```

Sin esto, los atributos `th:*` no funcionan.

---

### Mostrar texto — `th:text`

```html
<td th:text="${pedido.producto}"></td>
```

Reemplaza el contenido del tag con el valor de la expresión.

---

### Iterar lista — `th:each`

```html
<!-- Sin iterStat -->
<tr th:each="pedido : ${pedidos}">

<!-- Con iterStat (acceso a índice, count, etc.) -->
<tr th:each="pedido, iter : ${pedidos}">
    <td th:text="${iter.count}"></td>   <!-- 1, 2, 3... -->
    <td th:text="${iter.index}"></td>  <!-- 0, 1, 2... -->
</tr>
```

**Formato**: `th:each="elemento, stat : ${lista}"`

---

### URL dinámica — `th:action` con `@{}`

```html
<!-- URL estática -->
<form th:action="@{/pedido/guardar}" method="post">

<!-- URL con PathVariable -->
<form th:action="@{/pedido/actualizar/{id}(id=${pedido.id_pedido})}" method="post">
<form th:action="@{/pedido/eliminar/{id}(id=${pedido.id_pedido})}" method="post">
```

**Formato con parámetro**: `@{/ruta/{var}(var=${expresion})}`

---

### Valores en inputs — `th:value`

```html
<input type="text" name="producto" th:value="${pedido.producto}">
<input type="number" name="cantidad" th:value="${pedido.cantidad}">
```

Precarga el valor en el campo al editar.

---

### Select con options dinámicos — `th:each` + `th:value` + `th:text` + `th:selected`

```html
<select name="clienteId">
    <option th:each="cliente : ${clientes}"
            th:value="${cliente.id_cliente}"
            th:text="${cliente.nombre}"
            th:selected="${pedido.cliente != null and cliente.id_cliente == pedido.cliente.id_cliente}">
    </option>
</select>
```

- `th:value` → el valor que se envía al submit
- `th:text` → lo que ve el usuario
- `th:selected` → marca el option correcto al editar

---

### ID dinámico — `th:id`

```html
<div th:id="'modalEditar' + ${pedido.id_pedido}">
```

Concatenar string literal (con comillas simples) + expresión `${}`.
Resultado: `modalEditar1`, `modalEditar2`, etc.

---

### Atributos genéricos — `th:attr`

Cuando el atributo HTML no tiene equivalente `th:*` específico:

```html
<button th:attr="data-bs-target='#modalEditar' + ${pedido.id_pedido}">Editar</button>
```

Esto genera: `data-bs-target="#modalEditar1"`

---

### Condicional inline (ternario)

```html
<td th:text="${pedido.cliente != null ? pedido.cliente.nombre : 'Sin cliente'}"></td>
```

---

### Texto dentro de tag con `th:text` vs `[[${...}]]`

```html
<!-- Con th:text (reemplaza contenido) -->
<strong th:text="${pedido.producto}"></strong>

<!-- Inline en texto (solo en cuerpos de texto) -->
<p>El pedido es [[${pedido.producto}]]</p>
```

---

## 4. BOOTSTRAP MODALS — Lo que debes recordar

### Estructura mínima de un modal

```html
<!-- BOTÓN que abre el modal -->
<button type="button"
        data-bs-toggle="modal"
        data-bs-target="#miModal">
    Abrir
</button>

<!-- EL MODAL en sí -->
<div class="modal fade" id="miModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">

            <div class="modal-header">
                <h5 class="modal-title">Título</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>

            <div class="modal-body">
                <!-- contenido / formulario -->
            </div>

            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                <button type="submit" class="btn btn-primary">Guardar</button>
            </div>

        </div>
    </div>
</div>
```

### Atributos clave de Bootstrap

| Atributo | Qué hace |
|---|---|
| `data-bs-toggle="modal"` | Le dice a Bootstrap que este elemento abre un modal |
| `data-bs-target="#id"` | El `id` del modal que se va a abrir |
| `data-bs-dismiss="modal"` | Cierra el modal (botón X y Cancelar) |
| `class="modal fade"` | Clase obligatoria en el div raíz del modal |
| `tabindex="-1"` | Accesibilidad, requerido por Bootstrap |

### Modal CREAR (id estático)

```html
<!-- Botón -->
<button data-bs-toggle="modal" data-bs-target="#modalCrear">Nuevo</button>

<!-- Modal -->
<div class="modal fade" id="modalCrear" tabindex="-1">
    <div class="modal-dialog"><div class="modal-content">
        <form th:action="@{/pedido/guardar}" method="post">
            <!-- campos vacíos -->
        </form>
    </div></div>
</div>
```

### Modal EDITAR (id dinámico con Thymeleaf)

El truco es que cada fila genera su propio modal con id único:

```html
<!-- Botón en la tabla (dentro de th:each) -->
<button data-bs-toggle="modal"
        th:attr="data-bs-target='#modalEditar' + ${pedido.id_pedido}">
    Editar
</button>

<!-- Modal (también dentro de th:each) -->
<div class="modal fade"
     th:id="'modalEditar' + ${pedido.id_pedido}"
     tabindex="-1">
    <div class="modal-dialog"><div class="modal-content">
        <form th:action="@{/pedido/actualizar/{id}(id=${pedido.id_pedido})}" method="post">
            <input type="text" name="producto" th:value="${pedido.producto}">
            <!-- más campos con th:value -->
        </form>
    </div></div>
</div>
```

### Modal ELIMINAR (confirmación)

Igual que editar, pero el body es solo un mensaje de confirmación:

```html
<button data-bs-toggle="modal"
        th:attr="data-bs-target='#modalEliminar' + ${pedido.id_pedido}">
    Eliminar
</button>

<div class="modal fade"
     th:id="'modalEliminar' + ${pedido.id_pedido}"
     tabindex="-1">
    <div class="modal-dialog"><div class="modal-content">
        <form th:action="@{/pedido/eliminar/{id}(id=${pedido.id_pedido})}" method="post">
            <div class="modal-header">
                <h5 class="modal-title">Eliminar</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <p>¿Seguro que deseas eliminar
                   <strong th:text="${pedido.producto}"></strong>?
                </p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                <button type="submit" class="btn btn-danger">Eliminar</button>
            </div>
        </form>
    </div></div>
</div>
```

---

## 5. FLUJO COMPLETO — De clic a BD

```
Usuario hace clic en "Guardar"
    ↓
Formulario HTML → POST /pedido/guardar
    ↓
@PostMapping("/guardar") en PedidoController
    ↓
@ModelAttribute → Spring mapea campos del form al objeto Pedido
@RequestParam  → captura clienteId (el <select> lo envió)
    ↓
clienteService.read(clienteId) → busca el Cliente en BD
pedido.setCliente(cliente)     → asigna la relación
pedidoService.save(pedido)     → INSERT en BD
    ↓
return "redirect:/pedido"
    ↓
GET /pedido → index() → recarga la lista actualizada
```

---

## 6. CHECKLIST RÁPIDO PARA EL EXAMEN

### Controller
- [ ] `@Controller` + `@RequestMapping("/entidad")`
- [ ] GET: agrega todo a `model.addAttribute()`; retorna `"carpeta/index"`
- [ ] POST guardar: `@ModelAttribute` + `@RequestParam` para FKs; `redirect:`
- [ ] POST actualizar: `@PathVariable` + setear el id + setear relaciones
- [ ] POST eliminar: solo `@PathVariable`; llama delete; `redirect:`

### Thymeleaf
- [ ] `xmlns:th="http://www.thymeleaf.org"` en `<html>`
- [ ] `th:each="item, stat : ${lista}"` para iterar
- [ ] `th:text="${obj.campo}"` para mostrar
- [ ] `th:value="${obj.campo}"` para precargar inputs
- [ ] `@{/ruta/{id}(id=${obj.id})}` para URLs con PathVariable
- [ ] `th:id="'prefijo' + ${obj.id}"` para IDs únicos
- [ ] `th:attr="data-bs-target='#prefijo' + ${obj.id}"` para atributos custom
- [ ] `th:selected="${cond}"` para marcar el option correcto

### Bootstrap Modal
- [ ] Botón: `data-bs-toggle="modal"` + `data-bs-target="#id"`
- [ ] Modal: `class="modal fade"` + `id="..."` + `tabindex="-1"`
- [ ] Tres secciones: `modal-header`, `modal-body`, `modal-footer`
- [ ] Cerrar: `data-bs-dismiss="modal"` en el X y en Cancelar
- [ ] Script al final del body: `<script src="bootstrap.bundle.min.js">`
